package com.college.dao;

import com.college.model.Student;
import com.college.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean register(Student student) throws SQLException {
        String sql = "INSERT INTO students(name,email,password,mobile,role) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail().trim().toLowerCase());
            ps.setString(3, student.getPassword());
            ps.setString(4, student.getMobile());
            ps.setString(5, "STUDENT");
            return ps.executeUpdate() == 1;
        }
    }

    public Student authenticate(String email, String password) throws SQLException {
        String sql = "SELECT id,name,email,password,mobile,role FROM students WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student student = map(rs);
                    if (com.college.util.PasswordUtil.verify(password, student.getPassword())) {
                        return student;
                    }
                }
            }
        }
        return null;
    }

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id,name,email,password,mobile,role FROM students ORDER BY name";
        List<Student> students = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Student student = map(rs);
                student.setPassword(null);
                students.add(student);
            }
        }
        return students;
    }

    private Student map(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setName(rs.getString("name"));
        student.setEmail(rs.getString("email"));
        student.setPassword(rs.getString("password"));
        student.setMobile(rs.getString("mobile"));
        student.setRole(rs.getString("role"));
        return student;
    }
}
