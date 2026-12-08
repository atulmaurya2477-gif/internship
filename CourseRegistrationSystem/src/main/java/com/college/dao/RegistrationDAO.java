package com.college.dao;

import com.college.model.Course;
import com.college.model.Registration;
import com.college.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RegistrationDAO {
    public enum RegistrationResult {
        SUCCESS, ALREADY_REGISTERED, NO_SEATS, COURSE_NOT_FOUND, ERROR
    }

    public RegistrationResult register(int studentId, int courseId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String duplicateSql = "SELECT 1 FROM registrations WHERE student_id=? AND course_id=?";
                try (PreparedStatement ps = con.prepareStatement(duplicateSql)) {
                    ps.setInt(1, studentId);
                    ps.setInt(2, courseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return RegistrationResult.ALREADY_REGISTERED;
                        }
                    }
                }

                String seatSql = "SELECT available_seats FROM courses WHERE id=? FOR UPDATE";
                int seats;
                try (PreparedStatement ps = con.prepareStatement(seatSql)) {
                    ps.setInt(1, courseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return RegistrationResult.COURSE_NOT_FOUND;
                        }
                        seats = rs.getInt(1);
                    }
                }
                if (seats <= 0) {
                    con.rollback();
                    return RegistrationResult.NO_SEATS;
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO registrations(student_id,course_id,registration_date) VALUES(?,?,CURRENT_TIMESTAMP)")) {
                    ps.setInt(1, studentId);
                    ps.setInt(2, courseId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE courses SET available_seats=available_seats-1 WHERE id=?")) {
                    ps.setInt(1, courseId);
                    ps.executeUpdate();
                }
                con.commit();
                return RegistrationResult.SUCCESS;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<Course> findStudentCourses(int studentId) throws SQLException {
        String sql = "SELECT c.id,c.name,c.instructor,c.duration,c.total_seats,c.available_seats "
                + "FROM courses c JOIN registrations r ON r.course_id=c.id "
                + "WHERE r.student_id=? ORDER BY c.name";
        List<Course> courses = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course course = new Course();
                    course.setId(rs.getInt("id"));
                    course.setName(rs.getString("name"));
                    course.setInstructor(rs.getString("instructor"));
                    course.setDuration(rs.getInt("duration"));
                    course.setTotalSeats(rs.getInt("total_seats"));
                    course.setAvailableSeats(rs.getInt("available_seats"));
                    courses.add(course);
                }
            }
        }
        return courses;
    }

    public List<Registration> findAll() throws SQLException {
        String sql = "SELECT r.id,r.student_id,r.course_id,r.registration_date,"
                + " s.name AS student_name,s.email AS student_email,c.name AS course_name "
                + "FROM registrations r JOIN students s ON s.id=r.student_id "
                + "JOIN courses c ON c.id=r.course_id ORDER BY r.registration_date DESC";
        List<Registration> registrations = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Registration registration = new Registration();
                registration.setId(rs.getInt("id"));
                registration.setStudentId(rs.getInt("student_id"));
                registration.setCourseId(rs.getInt("course_id"));
                registration.setStudentName(rs.getString("student_name"));
                registration.setStudentEmail(rs.getString("student_email"));
                registration.setCourseName(rs.getString("course_name"));
                registration.setRegistrationDate(rs.getTimestamp("registration_date"));
                registrations.add(registration);
            }
        }
        return registrations;
    }

    public Map<String, Long> courseReport() throws SQLException {
        return findAll().stream().collect(Collectors.groupingBy(
                Registration::getCourseName, Collectors.counting()));
    }
}
