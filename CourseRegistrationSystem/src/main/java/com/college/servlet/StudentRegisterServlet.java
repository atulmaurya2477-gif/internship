package com.college.servlet;

import com.college.dao.StudentDAO;
import com.college.model.Student;
import com.college.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class StudentRegisterServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String mobile = req.getParameter("mobile");
        if (name == null || name.trim().isEmpty()
                || email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
                || password == null || password.length() < 6
                || mobile == null || !mobile.matches("\\d{10,15}")) {
            req.setAttribute("error", "Please enter valid registration details.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        try {
            if (studentDAO.emailExists(email)) {
                req.setAttribute("error", "Email is already registered.");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }
            Student student = new Student();
            student.setName(name.trim());
            student.setEmail(email.trim());
            student.setPassword(PasswordUtil.hash(password));
            student.setMobile(mobile.trim());
            studentDAO.register(student);
            req.setAttribute("success", "Registration successful. Please log in.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        } catch (Exception ex) {
            req.setAttribute("error", "Registration failed. Please try again.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        }
    }
}
