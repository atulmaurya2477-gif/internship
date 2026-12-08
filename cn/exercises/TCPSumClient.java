import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPSumClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5001;

        try (Socket socket = new Socket(host, port);
             PrintWriter out = NetUtils.writer(socket);
             BufferedReader in = NetUtils.reader(socket);
             Scanner scanner = new Scanner(System.in)) {

            String num1;
            String num2;
            if (args.length >= 2) {
                num1 = args[0];
                num2 = args[1];
            } else {
                System.out.print("Enter first number: ");
                num1 = scanner.next();
                System.out.print("Enter second number: ");
                num2 = scanner.next();
            }

            out.println(num1 + " " + num2);
            System.out.println("Server response: " + in.readLine());
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
