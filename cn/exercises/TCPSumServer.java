import java.io.*;
import java.net.*;

public class TCPSumServer {
    public static void main(String[] args) {
        int port = 5001;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("TCP Sum Server listening on port " + port + "...");

            try (Socket socket = server.accept();
                 BufferedReader in = NetUtils.reader(socket);
                 PrintWriter out = NetUtils.writer(socket)) {

                System.out.println("Client connected: " + socket.getInetAddress().getHostAddress());

                String line = in.readLine();
                if (line == null || line.trim().isEmpty()) {
                    out.println("ERROR: No numbers received.");
                    return;
                }

                String[] parts = line.trim().split("\\s+");
                if (parts.length < 2) {
                    out.println("ERROR: Please send two numbers separated by space.");
                    return;
                }

                double sum = Double.parseDouble(parts[0]) + Double.parseDouble(parts[1]);
                String result = NetUtils.formatNumber(sum);

                System.out.println("Received: " + parts[0] + " and " + parts[1] + " | Sum = " + result);
                out.println("Sum = " + result);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format received: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
