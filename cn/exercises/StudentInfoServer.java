import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class StudentInfoServer {
    private static final int PORT = 5002;
    private static final Map<String, Student> STUDENTS = new ConcurrentHashMap<>();

    static class Student {
        final String rollNo;
        final String name;
        final String course;
        final String gpa;

        Student(String rollNo, String name, String course, String gpa) {
            this.rollNo = rollNo;
            this.name = name;
            this.course = course;
            this.gpa = gpa;
        }

        @Override
        public String toString() {
            return String.format("Roll No: %s | Name: %s | Course: %s | GPA: %s",
                    rollNo, name, course, gpa);
        }
    }

    public static void main(String[] args) {
        seedInitialStudents();
        System.out.println("Student Information Server running on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void seedInitialStudents() {
        STUDENTS.put("101", new Student("101", "Aarav Sharma", "B.Tech CS", "8.9"));
        STUDENTS.put("102", new Student("102", "Priya Verma", "B.Tech IT", "9.2"));
        STUDENTS.put("103", new Student("103", "Rohan Patel", "MCA", "8.5"));
    }

    private static void handleClient(Socket socket) {
        System.out.println("Client connected: " + socket.getInetAddress().getHostAddress());
        try (socket;
             BufferedReader in = NetUtils.reader(socket);
             PrintWriter out = NetUtils.writer(socket)) {

            out.println("Connected to Student Information System.");
            String request;
            while ((request = in.readLine()) != null) {
                String trimmed = request.trim();
                if (trimmed.equalsIgnoreCase("EXIT")) {
                    out.println("Goodbye!");
                    break;
                }
                out.println(processCommand(trimmed));
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + e.getMessage());
        }
    }

    private static String notFoundMessage(String rollNo) {
        return "Student with Roll No " + rollNo + " not found.";
    }

    private static String processCommand(String command) {
        if (command.equalsIgnoreCase("LIST")) {
            if (STUDENTS.isEmpty()) {
                return "No student records found.";
            }
            List<String> keys = new ArrayList<>(STUDENTS.keySet());
            Collections.sort(keys);
            StringBuilder sb = new StringBuilder();
            for (String key : keys) {
                if (sb.length() > 0) sb.append(" ;; ");
                sb.append(STUDENTS.get(key));
            }
            return sb.toString();
        }

        if (command.toUpperCase().startsWith("GET ")) {
            String rollNo = command.substring(4).trim();
            Student student = STUDENTS.get(rollNo);
            return (student != null) ? student.toString() : notFoundMessage(rollNo);
        }

        if (command.toUpperCase().startsWith("ADD ")) {
            String payload = command.substring(4).trim();
            String[] parts = payload.split("\\|", -1);
            if (parts.length != 4 || parts[0].trim().isEmpty()) {
                return "ERROR: Use ADD <rollNo>|<name>|<course>|<gpa>";
            }
            String rollNo = parts[0].trim();
            Student student = new Student(
                    rollNo, parts[1].trim(), parts[2].trim(), parts[3].trim());
            STUDENTS.put(rollNo, student);
            return "Saved: " + student;
        }

        if (command.toUpperCase().startsWith("DELETE ")) {
            String rollNo = command.substring(7).trim();
            Student removed = STUDENTS.remove(rollNo);
            return (removed != null) ? "Deleted student Roll No " + rollNo : notFoundMessage(rollNo);
        }

        return "Unknown command. Supported: LIST, GET <rollNo>, ADD <rollNo>|<name>|<course>|<gpa>, DELETE <rollNo>, EXIT";
    }
}
