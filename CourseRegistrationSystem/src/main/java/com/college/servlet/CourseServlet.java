package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/courses")
public class CourseServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Course> courses = courseDAO.findAll();
            String duration = req.getParameter("duration");
            String sort = req.getParameter("sort");
            if ("available".equals(duration)) {
                courses = courses.stream().filter(c -> c.getAvailableSeats() > 0).collect(Collectors.toList());
            } else if (duration != null && !duration.isBlank()) {
                try {
                    int maximum = Integer.parseInt(duration);
                    courses = courses.stream().filter(c -> c.getDuration() <= maximum).collect(Collectors.toList());
                } catch (NumberFormatException ignored) {
                }
            }
            if ("seats".equals(sort)) {
                courses.sort(Comparator.comparingInt(Course::getAvailableSeats).reversed());
            } else if ("duration".equals(sort)) {
                courses.sort(Comparator.comparingInt(Course::getDuration));
            } else {
                courses.sort(Comparator.comparing(Course::getName));
            }
            req.setAttribute("courses", courses);
            req.getRequestDispatcher("/courses.jsp").forward(req, resp);
        } catch (Exception ex) {
            req.setAttribute("error", "Unable to load courses.");
            req.getRequestDispatcher("/courses.jsp").forward(req, resp);
        }
    }
}
