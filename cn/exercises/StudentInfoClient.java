import java.io.*;
import java.net.*;
import java.util.Scanner;

public class StudentInfoClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5002;

        try (Socket socket = new Socket(host, port);
             BufferedReader in = NetUtils.reader(socket);
             PrintWriter out = NetUtils.writer(socket);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println(in.readLine());

            if (args.length > 0) {
                sendAndPrint(out, in, String.join(" ", args));
                out.println("EXIT");
                in.readLine();
                return;
            }

            while (true) {
                System.out.println("\n--- Student Information System ---");
                System.out.println("1. List all students");
                System.out.println("2. Search student by Roll No");
                System.out.println("3. Add / Update student");
                System.out.println("4. Delete student");
                System.out.println("5. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        sendAndPrint(out, in, "LIST");
                        break;
                    case "2":
                        System.out.print("Enter Roll No: ");
                        sendAndPrint(out, in, "GET " + scanner.nextLine().trim());
                        break;
                    case "3":
                        System.out.print("Roll No: ");
                        String roll = scanner.nextLine().trim();
                        System.out.print("Name: ");
                        String name = scanner.nextLine().trim();
                        System.out.print("Course: ");
                        String course = scanner.nextLine().trim();
                        System.out.print("GPA: ");
                        String gpa = scanner.nextLine().trim();
                        sendAndPrint(out, in, "ADD " + roll + "|" + name + "|" + course + "|" + gpa);
                        break;
                    case "4":
                        System.out.print("Enter Roll No to delete: ");
                        sendAndPrint(out, in, "DELETE " + scanner.nextLine().trim());
                        break;
                    case "5":
                        out.println("EXIT");
                        System.out.println(in.readLine());
                        return;
                    default:
                        System.out.println("Invalid option. Enter 1-5.");
                }
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    private static void sendAndPrint(PrintWriter out, BufferedReader in, String command)
            throws IOException {
        out.println(command);
        String response = in.readLine();
        if (response == null) {
            System.out.println("No response from server.");
            return;
        }
        for (String line : response.split(" ;; ")) {
            System.out.println(line);
        }
    }
}
