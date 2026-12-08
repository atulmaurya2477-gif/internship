import java.net.*;
import java.util.Scanner;

public class UDPSquareClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 6001;

        try (DatagramSocket socket = new DatagramSocket();
             Scanner scanner = new Scanner(System.in)) {

            String input;
            if (args.length >= 1) {
                input = args[0];
            } else {
                System.out.print("Enter a number to square: ");
                input = scanner.next();
            }

            NetUtils.sendUdp(socket, input, InetAddress.getByName(host), port);
            DatagramPacket receivePacket = NetUtils.receiveUdp(socket);
            System.out.println("Server response: " + NetUtils.extractMessage(receivePacket));
        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
