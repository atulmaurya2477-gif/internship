<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Admin Dashboard</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<header><h2>Administrator Dashboard</h2><nav><a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/admin/courses">Manage Courses</a><a href="${pageContext.request.contextPath}/logout">Logout</a></nav></header>
<div class="container">
    <c:if test="${not empty error}"><p class="error">${error}</p></c:if>
    <div class="grid">
        <div class="card"><h3>Students</h3><strong>${students.size()}</strong></div>
        <div class="card"><h3>Courses</h3><strong>${courses.size()}</strong></div>
        <div class="card"><h3>Registrations</h3><strong>${registrations.size()}</strong></div>
    </div>

    <div class="card">
        <h3>Course-wise Registration Report</h3>
        <table><thead><tr><th>Course</th><th>Students Registered</th></tr></thead><tbody>
        <c:forEach var="entry" items="${report}">
            <tr><td>${entry.key}</td><td>${entry.value}</td></tr>
        </c:forEach>
        </tbody></table>
    </div>

    <div class="card">
        <h3>All Registrations</h3>
        <table><thead><tr><th>Student</th><th>Email</th><th>Course</th><th>Date</th></tr></thead><tbody>
        <c:forEach var="registration" items="${registrations}">
            <tr><td>${registration.studentName}</td><td>${registration.studentEmail}</td><td>${registration.courseName}</td><td>${registration.registrationDate}</td></tr>
        </c:forEach>
        </tbody></table>
        <c:if test="${empty registrations}"><p>No registrations yet.</p></c:if>
    </div>

    <div class="card">
        <h3>Students</h3>
        <table><thead><tr><th>Name</th><th>Email</th><th>Mobile</th><th>Role</th></tr></thead><tbody>
        <c:forEach var="student" items="${students}">
            <tr><td>${student.name}</td><td>${student.email}</td><td>${student.mobile}</td><td>${student.role}</td></tr>
        </c:forEach>
        </tbody></table>
    </div>
</div>
</body>
</html>
