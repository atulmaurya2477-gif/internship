import java.io.*;
import java.net.*;

public class ChatClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5555;

    public static void main(String[] args) {
        BufferedReader consoleIn = new BufferedReader(new InputStreamReader(System.in));

        try {
            String host;
            int port;

            if (args.length > 0) {
                host = args[0];
                port = (args.length > 1) ? Integer.parseInt(args[1]) : DEFAULT_PORT;
            } else {
                System.out.print("Enter Server IP (press Enter for localhost): ");
                String enteredHost = consoleIn.readLine();
                host = (enteredHost == null || enteredHost.trim().isEmpty())
                        ? DEFAULT_HOST
                        : enteredHost.trim();

                System.out.print("Enter Server Port (press Enter for " + DEFAULT_PORT + "): ");
                String enteredPort = consoleIn.readLine();
                port = (enteredPort == null || enteredPort.trim().isEmpty())
                        ? DEFAULT_PORT
                        : Integer.parseInt(enteredPort.trim());
            }

            runClient(host, port, consoleIn);
        } catch (NumberFormatException e) {
            System.out.println("Invalid port number.");
        } catch (IOException e) {
            System.out.println("Input error: " + e.getMessage());
        }
    }

    private static void runClient(String host, int port, BufferedReader consoleIn) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 5000);

            try (BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true)) {

                System.out.println("Connected to chat server at " + host + ":" + port);

                Thread readerThread = new Thread(() -> {
                    try {
                        String serverMsg;
                        while ((serverMsg = serverIn.readLine()) != null) {
                            System.out.println(serverMsg);
                        }
                    } catch (IOException ignored) {
                        // Socket closed on exit
                    }
                });
                readerThread.setDaemon(true);
                readerThread.start();

                String userInput;
                while ((userInput = consoleIn.readLine()) != null) {
                    serverOut.println(userInput);
                    if (userInput.trim().equalsIgnoreCase("/quit")) {
                        break;
                    }
                }

                readerThread.join(500);
            }
        } catch (ConnectException | SocketTimeoutException e) {
            System.out.println("Could not connect to " + host + ":" + port + " (" + e.getMessage() + ").");
            System.out.println("Make sure ChatServer is running, the IP/port match, and port " + port + " is allowed in Windows Firewall.");
        } catch (IOException | InterruptedException e) {
            System.out.println("Chat client error: " + e.getMessage());
        }
    }
}
