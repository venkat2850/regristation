<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.registration.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String email = HtmlUtil.escape((String) request.getAttribute("email"));
    String registered = request.getParameter("registered");
    String logout = request.getParameter("logout");
    String sessionErr = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Registration Portal</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

<nav class="navbar">
    <div class="navbar-brand">User Registration &amp; Admin Portal</div>
    <div class="navbar-links">
        <a href="<%= ctx %>/login" class="active">Login</a>
        <a href="<%= ctx %>/register">Register</a>
        <a href="<%= ctx %>/admin-login">Admin Login</a>
    </div>
</nav>

<div class="auth-wrapper">
    <div class="card">
        <div class="card-header">
            <h1>Account Login</h1>
            <p>Sign in with your registered email and password.</p>
        </div>

        <% if ("true".equals(registered)) { %>
            <div class="alert alert-success">Registration successful! Please log in below.</div>
        <% } %>
        <% if ("true".equals(logout)) { %>
            <div class="alert alert-info">You have been logged out successfully.</div>
        <% } %>
        <% if ("session".equals(sessionErr)) { %>
            <div class="alert alert-error">Please log in to continue.</div>
        <% } %>
        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <form action="<%= ctx %>/login" method="post">
            <input type="hidden" name="loginMode" value="user">

            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email" id="email" name="email" value="<%= email %>" placeholder="you@example.com" required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="Enter your password" required>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary btn-block">Sign In</button>
            </div>
        </form>

        <div class="auth-footer">
            <span>New here? <a href="<%= ctx %>/register">Create an account</a></span>
            <a href="<%= ctx %>/admin-login">Admin Portal &rarr;</a>
        </div>
    </div>
</div>

</body>
</html>
