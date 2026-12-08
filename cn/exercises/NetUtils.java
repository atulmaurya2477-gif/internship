import java.io.*;
import java.net.*;

/**
 * Shared networking and formatting helpers for practical exercises.
 */
public final class NetUtils {
    private static final int UDP_BUFFER_SIZE = 1024;

    private NetUtils() {
    }

    public static BufferedReader reader(Socket socket) throws IOException {
        return new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    public static PrintWriter writer(Socket socket) throws IOException {
        return new PrintWriter(socket.getOutputStream(), true);
    }

    public static void sendUdp(DatagramSocket socket, String message, InetAddress address, int port)
            throws IOException {
        byte[] data = message.getBytes();
        DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
        socket.send(packet);
    }

    public static DatagramPacket receiveUdp(DatagramSocket socket) throws IOException {
        byte[] buffer = new byte[UDP_BUFFER_SIZE];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);
        return packet;
    }

    public static String extractMessage(DatagramPacket packet) {
        return new String(packet.getData(), 0, packet.getLength());
    }

    public static String formatNumber(double value) {
        return (value == Math.rint(value))
                ? String.valueOf((long) value)
                : String.valueOf(value);
    }
}
