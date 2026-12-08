<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Available Courses</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body data-context="${pageContext.request.contextPath}">
<header>
    <h2>Welcome, ${sessionScope.student.name}</h2>
    <nav><a href="${pageContext.request.contextPath}/courses">Courses</a><a href="${pageContext.request.contextPath}/my-courses">My Courses</a><a href="${pageContext.request.contextPath}/logout">Logout</a></nav>
</header>
<div class="container">
    <c:if test="${not empty sessionScope.message}"><p class="${sessionScope.messageType}">${sessionScope.message}</p></c:if>
    <c:remove var="message" scope="session"/><c:remove var="messageType" scope="session"/>
    <form class="toolbar" method="get" action="${pageContext.request.contextPath}/courses">
        <div><label>Duration</label><select name="duration"><option value="">All</option><option value="available">Available seats only</option><option value="40">Up to 40 hours</option><option value="50">Up to 50 hours</option></select></div>
        <div><label>Sort by</label><select name="sort"><option value="name">Name</option><option value="duration">Duration</option><option value="seats">Available seats</option></select></div>
        <button type="submit">Apply</button>
    </form>
    <div class="grid">
        <c:forEach var="course" items="${courses}">
            <div class="course-card">
                <h3>${course.name}</h3>
                <p><strong>Instructor:</strong> ${course.instructor}</p>
                <p><strong>Duration:</strong> ${course.duration} hours</p>
                <p><strong>Available seats:</strong> <span class="seat-count">${course.availableSeats}</span></p>
                <form id="course-form-${course.id}" method="post" action="${pageContext.request.contextPath}/register-course">
                    <input type="hidden" name="courseId" value="${course.id}">
                    <button type="button" class="register-course" data-course-id="${course.id}" <c:if test="${course.availableSeats == 0}">disabled</c:if>>
                        <c:choose><c:when test="${course.availableSeats == 0}">Full</c:when><c:otherwise>Register</c:otherwise></c:choose>
                    </button>
                </form>
            </div>
        </c:forEach>
    </div>
    <c:if test="${empty courses}"><div class="card">No courses match the selected filters.</div></c:if>
</div>
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
