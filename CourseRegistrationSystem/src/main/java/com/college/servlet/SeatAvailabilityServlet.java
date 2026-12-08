package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.model.Course;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/seats")
public class SeatAvailabilityServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        try {
            Course course = courseDAO.findById(Integer.parseInt(req.getParameter("courseId")));
            if (course == null) {
                resp.getWriter().write("{\"available\":0,\"found\":false}");
            } else {
                resp.getWriter().write("{\"available\":" + course.getAvailableSeats() + ",\"found\":true}");
            }
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"available\":0,\"found\":false}");
        }
    }
}
