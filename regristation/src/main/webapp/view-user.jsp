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

    User targetUser = (User) request.getAttribute("targetUser");
    String error = (String) request.getAttribute("error");
    if (targetUser == null && error == null) {
        response.sendRedirect(ctx + "/user/show?id=" + currentUser.getId());
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Show User Details - Registration Portal</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

<nav class="navbar">
    <div class="navbar-brand">User Registration &amp; Admin Portal</div>
    <div class="navbar-links">
        <% if (currentUser.isAdmin()) { %>
            <a href="<%= ctx %>/admin/dashboard">Admin Dashboard</a>
        <% } else { %>
            <a href="<%= ctx %>/user/dashboard">My Profile</a>
        <% } %>
        <a href="<%= ctx %>/logout">Logout</a>
    </div>
</nav>

<div class="auth-wrapper wide">
    <div class="card">
        <div class="card-header">
            <h1>Show User Record</h1>
            <p>Detailed user information loaded from MySQL.</p>
        </div>

        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.escape(error) %></div>
        <% } else if (targetUser != null) { %>
            <div class="detail-list">
                <div class="detail-label">User ID</div>
                <div class="detail-value">#<%= targetUser.getId() %></div>

                <div class="detail-label">Full Name</div>
                <div class="detail-value"><%= HtmlUtil.escape(targetUser.getFullName()) %></div>

                <div class="detail-label">Email Address</div>
                <div class="detail-value"><%= HtmlUtil.escape(targetUser.getEmail()) %></div>

                <div class="detail-label">Phone Number</div>
                <div class="detail-value"><%= HtmlUtil.escape(targetUser.getPhone()) %></div>

                <div class="detail-label">City</div>
                <div class="detail-value"><%= HtmlUtil.escape(targetUser.getCity()) %></div>

                <div class="detail-label">Role</div>
                <div class="detail-value">
                    <span class="badge <%= targetUser.isAdmin() ? "badge-admin" : "badge-user" %>">
                        <%= HtmlUtil.escape(targetUser.getRole()) %>
                    </span>
                </div>

                <div class="detail-label">Created At</div>
                <div class="detail-value"><%= targetUser.getCreatedAt() != null ? targetUser.getCreatedAt().toString() : "-" %></div>

                <div class="detail-label">Last Updated</div>
                <div class="detail-value"><%= targetUser.getUpdatedAt() != null ? targetUser.getUpdatedAt().toString() : "-" %></div>
            </div>

            <div class="form-actions">
                <a href="<%= ctx %>/user/edit?id=<%= targetUser.getId() %>" class="btn btn-primary">Edit User</a>
                <a href="<%= ctx %><%= currentUser.isAdmin() ? "/admin/dashboard" : "/user/dashboard" %>" class="btn btn-secondary">
                    &larr; Back to Dashboard
                </a>
            </div>
        <% } %>
    </div>
</div>

</body>
</html>
