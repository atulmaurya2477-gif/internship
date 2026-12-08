<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Login</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<header><h2>Login</h2><a href="${pageContext.request.contextPath}/">Home</a></header>
<div class="container">
    <div class="card" style="max-width:480px;margin:auto">
        <c:if test="${not empty error}"><p class="error">${error}</p></c:if>
        <c:if test="${not empty success}"><p class="success">${success}</p></c:if>
        <p id="formError" class="error" style="display:none"></p>
        <form class="needs-validation" method="post" action="${pageContext.request.contextPath}/login">
            <label>Email</label><input type="email" name="email" required>
            <label>Password</label><input type="password" name="password" required minlength="6">
            <button type="submit" style="margin-top:16px">Login</button>
        </form>
        <p>New student? <a href="${pageContext.request.contextPath}/register">Register here</a></p>
        <small>Demo admin: admin@college.edu / admin123</small>
    </div>
</div>
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
