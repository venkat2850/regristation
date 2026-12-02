<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.registration.model.User" %>
<%@ page import="com.registration.util.AuthHelper" %>
<%@ page import="com.registration.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    User currentUser = AuthHelper.getCurrentUser(request);
    if (currentUser == null) {
        response.sendRedirect(ctx + "/login?error=session");
        return;
    }

    User user = (User) request.getAttribute("user");
    if (user == null) {
        response.sendRedirect(ctx + "/user/dashboard");
        return;
    }

    String error = (String) request.getAttribute("error");
    String updated = request.getParameter("updated");
    String queryErr = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile - Registration Portal</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

<nav class="navbar">
    <div class="navbar-brand">User Portal</div>
    <div class="navbar-links">
        <span class="navbar-user">Welcome, <strong><%= HtmlUtil.escape(user.getFullName()) %></strong></span>
        <a href="<%= ctx %>/user/dashboard" class="active">My Profile</a>
        <a href="<%= ctx %>/user/show?id=<%= user.getId() %>">Show Details</a>
        <a href="<%= ctx %>/user/edit?id=<%= user.getId() %>">Edit Profile</a>
        <% if (user.isAdmin()) { %>
            <a href="<%= ctx %>/admin/dashboard">Admin Dashboard</a>
        <% } %>
        <a href="<%= ctx %>/logout">Logout</a>
    </div>
</nav>

<div class="container">
    <div class="card">
        <div class="card-header">
            <h1>My Registered Details</h1>
            <p>View your account information or click Edit to update your profile.</p>
        </div>

        <% if ("true".equals(updated)) { %>
            <div class="alert alert-success">Your profile was updated successfully.</div>
        <% } %>
        <% if ("unauthorized".equals(queryErr)) { %>
            <div class="alert alert-error">You are only authorized to view and edit your own profile.</div>
        <% } else if ("notfound".equals(queryErr)) { %>
            <div class="alert alert-error">Requested record was not found.</div>
        <% } %>
        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <div class="detail-list">
            <div class="detail-label">User ID</div>
            <div class="detail-value">#<%= user.getId() %></div>

            <div class="detail-label">Full Name</div>
            <div class="detail-value"><%= HtmlUtil.escape(user.getFullName()) %></div>

            <div class="detail-label">Email Address</div>
            <div class="detail-value"><%= HtmlUtil.escape(user.getEmail()) %></div>

            <div class="detail-label">Phone Number</div>
            <div class="detail-value"><%= HtmlUtil.escape(user.getPhone()) %></div>

            <div class="detail-label">City</div>
            <div class="detail-value"><%= HtmlUtil.escape(user.getCity()) %></div>

            <div class="detail-label">Role</div>
            <div class="detail-value">
                <span class="badge <%= user.isAdmin() ? "badge-admin" : "badge-user" %>">
                    <%= HtmlUtil.escape(user.getRole()) %>
                </span>
            </div>

            <div class="detail-label">Registered On</div>
            <div class="detail-value"><%= user.getCreatedAt() != null ? user.getCreatedAt().toString() : "-" %></div>
        </div>

        <div class="form-actions">
            <a href="<%= ctx %>/user/edit?id=<%= user.getId() %>" class="btn btn-primary">Edit &amp; Update Profile</a>
            <a href="<%= ctx %>/user/show?id=<%= user.getId() %>" class="btn btn-secondary">Show Full View</a>
        </div>
    </div>
</div>

</body>
</html>
