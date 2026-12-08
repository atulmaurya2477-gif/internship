package com.college.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DBConnection {
    private static final String URL = System.getenv().getOrDefault("DB_URL",
            "jdbc:h2:file:./data/course_registration;MODE=MySQL;DATABASE_TO_LOWER=TRUE");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "sa");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "");
    private static boolean initialized;

    private DBConnection() {
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeDatabase();
            initialized = true;
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static void initializeDatabase() throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS students (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(150) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, mobile VARCHAR(15) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'STUDENT')");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS courses (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150) NOT NULL, instructor VARCHAR(100) NOT NULL, duration INT NOT NULL, total_seats INT NOT NULL, available_seats INT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS registrations (id INT AUTO_INCREMENT PRIMARY KEY, student_id INT NOT NULL, course_id INT NOT NULL, registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, UNIQUE (student_id, course_id), FOREIGN KEY (student_id) REFERENCES students(id), FOREIGN KEY (course_id) REFERENCES courses(id))");

            if (tableIsEmpty(connection, "courses")) {
                statement.executeUpdate("INSERT INTO courses(name,instructor,duration,total_seats,available_seats) VALUES ('Core Java','Anita Sharma',40,30,30)");
                statement.executeUpdate("INSERT INTO courses(name,instructor,duration,total_seats,available_seats) VALUES ('Advanced Web Development','Raj Verma',50,25,25)");
                statement.executeUpdate("INSERT INTO courses(name,instructor,duration,total_seats,available_seats) VALUES ('Database Systems','Meera Iyer',35,20,20)");
                statement.executeUpdate("INSERT INTO courses(name,instructor,duration,total_seats,available_seats) VALUES ('Cloud Computing','Kiran Patel',45,18,18)");
            }
            if (tableIsEmpty(connection, "students")) {
                statement.executeUpdate("INSERT INTO students(name,email,password,mobile,role) VALUES ('Administrator','admin@college.edu','" + PasswordUtil.hash("admin123").replace("'", "''") + "','9999999999','ADMIN')");
            }
        }
    }

    private static boolean tableIsEmpty(Connection connection, String tableName) throws SQLException {
        try (java.sql.PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM " + tableName);
             java.sql.ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }
}
