<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.registration.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String email = HtmlUtil.escape((String) request.getAttribute("email"));
    String sessionErr = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Login - Registration Portal</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

<nav class="navbar">
    <div class="navbar-brand">User Registration &amp; Admin Portal</div>
    <div class="navbar-links">
        <a href="<%= ctx %>/login">User Login</a>
        <a href="<%= ctx %>/register">Register</a>
        <a href="<%= ctx %>/admin-login" class="active">Admin Login</a>
    </div>
</nav>

<div class="auth-wrapper">
    <div class="card">
        <div class="card-header">
            <h1>Admin Login</h1>
            <p>Sign in with an administrator account to manage registered users.</p>
        </div>

        <% if ("session".equals(sessionErr)) { %>
            <div class="alert alert-error">Admin session required. Please log in.</div>
        <% } %>
        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <div class="alert alert-info">
            Default Admin: <strong>admin@example.com</strong> / <strong>admin123</strong>
        </div>

        <form action="<%= ctx %>/login" method="post">
            <input type="hidden" name="loginMode" value="admin">

            <div class="form-group">
                <label for="email">Admin Email</label>
                <input type="email" id="email" name="email" value="<%= email %>" placeholder="admin@example.com" required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="Enter admin password" required>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-admin btn-block">Sign In as Admin</button>
            </div>
        </form>

        <div class="auth-footer">
            <a href="<%= ctx %>/login">&larr; Back to User Login</a>
            <a href="<%= ctx %>/register">Register New User</a>
        </div>
    </div>
</div>

</body>
</html>
