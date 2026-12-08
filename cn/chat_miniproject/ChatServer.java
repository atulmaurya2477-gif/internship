import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {
    private static final int DEFAULT_PORT = 5555;
    private static final Map<String, ClientHandler> CLIENTS = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        try (ServerSocket serverSocket = new ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"))) {
            printStartupInfo(port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                new Thread(handler).start();
            }
        } catch (BindException e) {
            System.out.println("Port " + port + " is already in use. Close the existing ChatServer or pass another port.");
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void printStartupInfo(int port) {
        System.out.println("TCP Chat Server started on port " + port + " (listening on all interfaces).");
        System.out.println("  Same PC    : localhost:" + port);

        boolean foundLan = false;
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        System.out.println("  Other PC   : " + addr.getHostAddress() + ":" + port
                                + " (" + ni.getDisplayName() + ")");
                        foundLan = true;
                    }
                }
            }
        } catch (SocketException ignored) {
            // Best-effort LAN IP display
        }

        if (!foundLan) {
            System.out.println("  Other PC   : Run 'ipconfig' to find your IPv4 address, then connect to <IP>:" + port);
        }
        System.out.println("Waiting for clients to connect...");
    }

    static void broadcast(String message, ClientHandler exclude) {
        for (ClientHandler client : CLIENTS.values()) {
            if (client != exclude) {
                client.sendMessage(message);
            }
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        @Override
        public void run() {
            try (socket;
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

                this.out = writer;
                this.username = negotiateUsername(in, writer);
                if (this.username == null) {
                    return;
                }

                writer.println("Welcome, " + username + "! Commands: /list, /pm <user> <msg>, /help, /quit");
                System.out.println(username + " connected from " + socket.getRemoteSocketAddress());
                broadcast("[Server] " + username + " joined the chat.", this);

                String line;
                while ((line = in.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    if (trimmed.equalsIgnoreCase("/quit")) {
                        writer.println("[Server] You left the chat.");
                        break;
                    }
                    handleInput(trimmed);
                }
            } catch (IOException e) {
                System.out.println("Connection error for " + username + ": " + e.getMessage());
            } finally {
                if (username != null && CLIENTS.remove(username, this)) {
                    System.out.println(username + " disconnected.");
                    broadcast("[Server] " + username + " left the chat.", this);
                }
            }
        }

        private String negotiateUsername(BufferedReader in, PrintWriter writer) throws IOException {
            writer.println("Enter your username:");
            while (true) {
                String requested = in.readLine();
                if (requested == null) {
                    return null;
                }
                String clean = requested.trim().replaceAll("\\s+", "_");
                if (clean.isEmpty()) {
                    writer.println("Username cannot be empty. Enter your username:");
                    continue;
                }
                if (CLIENTS.putIfAbsent(clean, this) == null) {
                    return clean;
                }
                writer.println("Username '" + clean + "' is already taken. Enter another username:");
            }
        }

        private void handleInput(String input) {
            if (input.equalsIgnoreCase("/list")) {
                List<String> users = new ArrayList<>(CLIENTS.keySet());
                Collections.sort(users);
                sendMessage("[Online (" + users.size() + ")] " + String.join(", ", users));
                return;
            }

            if (input.equalsIgnoreCase("/help")) {
                sendMessage("[Commands] /list - online users | /pm <user> <msg> - private message | /quit - exit");
                return;
            }

            if (input.toLowerCase().startsWith("/pm ")) {
                String[] parts = input.split("\\s+", 3);
                if (parts.length < 3) {
                    sendMessage("[Server] Usage: /pm <user> <message>");
                    return;
                }
                ClientHandler target = CLIENTS.get(parts[1]);
                if (target == null) {
                    sendMessage("[Server] User '" + parts[1] + "' is not online.");
                    return;
                }
                target.sendMessage("[PM from " + username + "] " + parts[2]);
                sendMessage("[PM to " + parts[1] + "] " + parts[2]);
                return;
            }

            String formatted = "[" + username + "]: " + input;
            System.out.println(formatted);
            broadcast(formatted, this);
        }
    }
}
