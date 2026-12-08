package com.college.servlet;

import com.college.dao.RegistrationDAO;
import com.college.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = {"/register-course", "/my-courses"})
public class RegistrationServlet extends HttpServlet {
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Student student = (Student) req.getSession().getAttribute("student");
        try {
            req.setAttribute("courses", registrationDAO.findStudentCourses(student.getId()));
            req.getRequestDispatcher("/mycourses.jsp").forward(req, resp);
        } catch (Exception ex) {
            req.setAttribute("error", "Unable to load registered courses.");
            req.getRequestDispatcher("/mycourses.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Student student = (Student) req.getSession().getAttribute("student");
        try {
            int courseId = Integer.parseInt(req.getParameter("courseId"));
            RegistrationDAO.RegistrationResult result = registrationDAO.register(student.getId(), courseId);
            req.getSession().setAttribute("message", switch (result) {
                case SUCCESS -> "Course registered successfully.";
                case ALREADY_REGISTERED -> "You are already registered for this course.";
                case NO_SEATS -> "No seats are available for this course.";
                case COURSE_NOT_FOUND -> "Course was not found.";
                case ERROR -> "Registration could not be completed.";
            });
            req.getSession().setAttribute("messageType", result == RegistrationDAO.RegistrationResult.SUCCESS ? "success" : "error");
        } catch (Exception ex) {
            req.getSession().setAttribute("message", "Registration could not be completed.");
            req.getSession().setAttribute("messageType", "error");
        }
        resp.sendRedirect("courses");
    }
}
