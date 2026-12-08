package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/courses")
public class AdminCourseServlet extends HttpServlet {
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("courses", courseDAO.findAll());
            String id = req.getParameter("edit");
            if (id != null) {
                req.setAttribute("course", courseDAO.findById(Integer.parseInt(id)));
            }
            req.getRequestDispatcher("/admin/courses.jsp").forward(req, resp);
        } catch (Exception ex) {
            req.setAttribute("error", "Unable to load courses.");
            req.getRequestDispatcher("/admin/courses.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("delete".equals(action)) {
                courseDAO.delete(Integer.parseInt(req.getParameter("id")));
                req.getSession().setAttribute("message", "Course deleted.");
            } else {
                Course course = new Course();
                course.setName(req.getParameter("name").trim());
                course.setInstructor(req.getParameter("instructor").trim());
                course.setDuration(Integer.parseInt(req.getParameter("duration")));
                course.setTotalSeats(Integer.parseInt(req.getParameter("totalSeats")));
                course.setAvailableSeats(Integer.parseInt(req.getParameter("availableSeats")));

                if ("update".equals(action)) {
                    course.setId(Integer.parseInt(req.getParameter("id")));
                    courseDAO.update(course);
                    req.getSession().setAttribute("message", "Course updated.");
                } else {
                    courseDAO.add(course);
                    req.getSession().setAttribute("message", "Course added.");
                }
            }
            req.getSession().setAttribute("messageType", "success");
        } catch (Exception ex) {
            req.getSession().setAttribute("message", "Could not save course. Check course values.");
            req.getSession().setAttribute("messageType", "error");
        }
        resp.sendRedirect("courses");
    }
}
