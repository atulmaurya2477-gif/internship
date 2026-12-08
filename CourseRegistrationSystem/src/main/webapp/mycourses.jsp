<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>My Courses</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<header><h2>My Registered Courses</h2><nav><a href="${pageContext.request.contextPath}/courses">Courses</a><a href="${pageContext.request.contextPath}/logout">Logout</a></nav></header>
<div class="container">
    <c:if test="${not empty error}"><p class="error">${error}</p></c:if>
    <table>
        <thead><tr><th>Course</th><th>Instructor</th><th>Duration</th><th>Available Seats</th></tr></thead>
        <tbody>
        <c:forEach var="course" items="${courses}">
            <tr><td>${course.name}</td><td>${course.instructor}</td><td>${course.duration} hours</td><td>${course.availableSeats}</td></tr>
        </c:forEach>
        </tbody>
    </table>
    <c:if test="${empty courses}"><div class="card">You have not registered for any courses.</div></c:if>
</div>
</body>
</html>
