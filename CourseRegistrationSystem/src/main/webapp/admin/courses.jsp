<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Manage Courses</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<header><h2>Course Management</h2><nav><a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/logout">Logout</a></nav></header>
<div class="container">
    <c:if test="${not empty sessionScope.message}"><p class="${sessionScope.messageType}">${sessionScope.message}</p></c:if>
    <c:remove var="message" scope="session"/><c:remove var="messageType" scope="session"/>
    <div class="card">
        <h3><c:choose><c:when test="${not empty course}">Update Course</c:when><c:otherwise>Add Course</c:otherwise></c:choose></h3>
        <form class="needs-validation" method="post" action="${pageContext.request.contextPath}/admin/courses">
            <input type="hidden" name="action" value="<c:choose><c:when test="${not empty course}">update</c:when><c:otherwise>add</c:otherwise></c:choose>">
            <c:if test="${not empty course}"><input type="hidden" name="id" value="${course.id}"></c:if>
            <label>Name</label><input name="name" required value="${course.name}">
            <label>Instructor</label><input name="instructor" required value="${course.instructor}">
            <label>Duration (hours)</label><input type="number" name="duration" min="1" required value="${course.duration}">
            <label>Total Seats</label><input type="number" name="totalSeats" min="1" required value="${course.totalSeats}">
            <label>Available Seats</label><input type="number" name="availableSeats" min="0" required value="${course.availableSeats}">
            <button type="submit" style="margin-top:14px">Save Course</button>
        </form>
    </div>
    <div class="card">
        <h3>Course List</h3>
        <table><thead><tr><th>Name</th><th>Instructor</th><th>Duration</th><th>Seats</th><th>Actions</th></tr></thead><tbody>
        <c:forEach var="item" items="${courses}">
            <tr><td>${item.name}</td><td>${item.instructor}</td><td>${item.duration}</td><td>${item.availableSeats}/${item.totalSeats}</td>
            <td><a class="btn" href="${pageContext.request.contextPath}/admin/courses?edit=${item.id}">Edit</a>
                <form style="display:inline" method="post" action="${pageContext.request.contextPath}/admin/courses" onsubmit="return confirm('Delete this course?')">
                    <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${item.id}">
                    <button class="danger" type="submit">Delete</button>
                </form></td></tr>
        </c:forEach>
        </tbody></table>
    </div>
</div>
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
