package com.college.servlet;

import com.college.dao.StudentDAO;
import com.college.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        try {
            Student student = studentDAO.authenticate(email == null ? "" : email, password == null ? "" : password);
            if (student == null) {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }
            HttpSession session = req.getSession();
            session.setAttribute("student", student);
            session.setAttribute("role", student.getRole());
            resp.sendRedirect("ADMIN".equals(student.getRole()) ? "admin/dashboard" : "courses");
        } catch (Exception ex) {
            req.setAttribute("error", "Login could not be completed.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
