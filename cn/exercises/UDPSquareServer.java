import java.net.*;

public class UDPSquareServer {
    public static void main(String[] args) {
        int port = 6001;
        try (DatagramSocket socket = new DatagramSocket(port)) {
            System.out.println("UDP Square Server waiting on port " + port + "...");

            DatagramPacket receivePacket = NetUtils.receiveUdp(socket);
            String input = NetUtils.extractMessage(receivePacket).trim();
            System.out.println("Client sent: " + input);

            String reply;
            try {
                double number = Double.parseDouble(input);
                reply = "Square of " + input + " is " + NetUtils.formatNumber(number * number);
            } catch (NumberFormatException e) {
                reply = "ERROR: Invalid number '" + input + "'";
            }

            NetUtils.sendUdp(socket, reply, receivePacket.getAddress(), receivePacket.getPort());
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
