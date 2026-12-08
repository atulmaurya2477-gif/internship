<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Student Registration</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<header><h2>Student Registration</h2><a href="${pageContext.request.contextPath}/login">Login</a></header>
<div class="container">
    <div class="card" style="max-width:540px;margin:auto">
        <c:if test="${not empty error}"><p class="error">${error}</p></c:if>
        <p id="formError" class="error" style="display:none"></p>
        <form class="needs-validation" method="post" action="${pageContext.request.contextPath}/register">
            <label>Full Name</label><input type="text" name="name" required>
            <label>Email</label><input type="email" name="email" required>
            <label>Password</label><input type="password" name="password" required minlength="6">
            <label>Mobile</label><input type="text" name="mobile" required maxlength="15">
            <button type="submit" style="margin-top:16px">Create Account</button>
        </form>
    </div>
</div>
<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
