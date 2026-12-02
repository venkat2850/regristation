<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.registration.model.User" %>
<%@ page import="com.registration.util.AuthHelper" %>
<%@ page import="com.registration.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    User currentUser = AuthHelper.getCurrentUser(request);
    boolean isAdmin = currentUser != null && currentUser.isAdmin();

    String error = (String) request.getAttribute("error");
    String fullName = HtmlUtil.escape((String) request.getAttribute("fullName"));
    String email = HtmlUtil.escape((String) request.getAttribute("email"));
    String phone = HtmlUtil.escape((String) request.getAttribute("phone"));
    String city = HtmlUtil.escape((String) request.getAttribute("city"));
    String role = HtmlUtil.trimToEmpty((String) request.getAttribute("role"));
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Registration - Registration Portal</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

<nav class="navbar">
    <div class="navbar-brand">User Registration &amp; Admin Portal</div>
    <div class="navbar-links">
        <% if (isAdmin) { %>
            <a href="<%= ctx %>/admin/dashboard">Admin Dashboard</a>
            <a href="<%= ctx %>/register" class="active">Add User</a>
            <a href="<%= ctx %>/logout">Logout</a>
        <% } else { %>
            <a href="<%= ctx %>/login">Login</a>
            <a href="<%= ctx %>/register" class="active">Register</a>
            <a href="<%= ctx %>/admin-login">Admin Login</a>
        <% } %>
    </div>
</nav>

<div class="auth-wrapper wide">
    <div class="card">
        <div class="card-header">
            <h1><%= isAdmin ? "Add New User" : "User Registration" %></h1>
            <p><%= isAdmin ? "Create a new user or admin account in MySQL." : "Fill in your details to create an account." %></p>
        </div>

        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <form action="<%= ctx %>/register" method="post">
            <div class="form-grid">
                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName" value="<%= fullName %>" placeholder="John Doe" required minlength="2">
                </div>

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" value="<%= email %>" placeholder="john@example.com" required>
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone" value="<%= phone %>" placeholder="9876543210" required minlength="7" maxlength="20">
                </div>

                <div class="form-group">
                    <label for="city">City</label>
                    <input type="text" id="city" name="city" value="<%= city %>" placeholder="Hyderabad" required minlength="2">
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" placeholder="Minimum 6 characters" required minlength="6">
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Re-enter password" required minlength="6">
                </div>

                <div class="form-group full">
                    <label for="role">Account Role</label>
                    <select id="role" name="role">
                        <option value="USER" <%= !"ADMIN".equalsIgnoreCase(role) ? "selected" : "" %>>USER (Standard User)</option>
                        <option value="ADMIN" <%= "ADMIN".equalsIgnoreCase(role) ? "selected" : "" %>>ADMIN (Admin Access)</option>
                    </select>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary btn-block">
                    <%= isAdmin ? "Create Account" : "Register Now" %>
                </button>
            </div>
        </form>

        <div class="auth-footer">
            <% if (isAdmin) { %>
                <a href="<%= ctx %>/admin/dashboard">&larr; Back to Admin Dashboard</a>
            <% } else { %>
                <span>Already registered? <a href="<%= ctx %>/login">Sign in here</a></span>
                <a href="<%= ctx %>/admin-login">Admin Login</a>
            <% } %>
        </div>
    </div>
</div>

</body>
</html>
