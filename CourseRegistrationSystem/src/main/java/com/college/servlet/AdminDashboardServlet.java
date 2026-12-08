package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.dao.RegistrationDAO;
import com.college.dao.StudentDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("students", studentDAO.findAll());
            req.setAttribute("courses", courseDAO.findAll());
            req.setAttribute("registrations", registrationDAO.findAll());
            req.setAttribute("report", registrationDAO.courseReport());
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        } catch (Exception ex) {
            req.setAttribute("error", "Unable to load admin dashboard.");
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        }
    }
}
