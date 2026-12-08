package com.college.filter;

import com.college.model.Student;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter(urlPatterns = {"/courses", "/courses.jsp", "/my-courses", "/mycourses.jsp",
        "/register-course", "/admin/*", "/api/*"})
public class AuthenticationFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        Student student = session == null ? null : (Student) session.getAttribute("student");
        if (student == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String path = req.getRequestURI();
        if (path.contains("/admin/") && !"ADMIN".equals(student.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator access required.");
            return;
        }
        chain.doFilter(request, response);
    }
}
