package com.college.dao;

import com.college.model.Course;
import com.college.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CourseDAO {
    public List<Course> findAll() throws SQLException {
        String sql = "SELECT id,name,instructor,duration,total_seats,available_seats FROM courses";
        List<Course> courses = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(map(rs));
            }
        }
        return courses.stream()
                .sorted(java.util.Comparator.comparing(Course::getName))
                .collect(Collectors.toList());
    }

    public List<Course> findAvailable() throws SQLException {
        return findAll().stream()
                .filter(course -> course.getAvailableSeats() > 0)
                .collect(Collectors.toList());
    }

    public Course findById(int id) throws SQLException {
        String sql = "SELECT id,name,instructor,duration,total_seats,available_seats FROM courses WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean add(Course course) throws SQLException {
        String sql = "INSERT INTO courses(name,instructor,duration,total_seats,available_seats) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, course.getName());
            ps.setString(2, course.getInstructor());
            ps.setInt(3, course.getDuration());
            ps.setInt(4, course.getTotalSeats());
            ps.setInt(5, course.getAvailableSeats());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean update(Course course) throws SQLException {
        String sql = "UPDATE courses SET name=?, instructor=?, duration=?, total_seats=?, available_seats=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, course.getName());
            ps.setString(2, course.getInstructor());
            ps.setInt(3, course.getDuration());
            ps.setInt(4, course.getTotalSeats());
            ps.setInt(5, course.getAvailableSeats());
            ps.setInt(6, course.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM courses WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setId(rs.getInt("id"));
        course.setName(rs.getString("name"));
        course.setInstructor(rs.getString("instructor"));
        course.setDuration(rs.getInt("duration"));
        course.setTotalSeats(rs.getInt("total_seats"));
        course.setAvailableSeats(rs.getInt("available_seats"));
        return course;
    }
}
