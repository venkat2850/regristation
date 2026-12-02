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
        response.sendRedirect(ctx + "/user/edit?id=" + currentUser.getId());
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit &amp; Update User - Registration Portal</title>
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
            <h1>Edit &amp; Update User</h1>
            <p>Modify details below and click Update to save changes to MySQL.</p>
        </div>

        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <% if (targetUser != null) { %>
        <form action="<%= ctx %>/user/update" method="post">
            <input type="hidden" name="id" value="<%= targetUser.getId() %>">

            <div class="form-grid">
                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName"
                           value="<%= HtmlUtil.escape(targetUser.getFullName()) %>" required minlength="2">
                </div>

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email"
                           value="<%= HtmlUtil.escape(targetUser.getEmail()) %>" required>
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone"
                           value="<%= HtmlUtil.escape(targetUser.getPhone()) %>" required minlength="7" maxlength="20">
                </div>

                <div class="form-group">
                    <label for="city">City</label>
                    <input type="text" id="city" name="city"
                           value="<%= HtmlUtil.escape(targetUser.getCity()) %>" required minlength="2">
                </div>

                <div class="form-group">
                    <label for="password">New Password (Optional)</label>
                    <input type="password" id="password" name="password"
                           placeholder="Leave blank to keep current password" minlength="6">
                    <span class="hint">Only fill if you want to change the password.</span>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm New Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword"
                           placeholder="Repeat new password" minlength="6">
                </div>

                <% if (currentUser.isAdmin()) { %>
                    <div class="form-group full">
                        <label for="role">Role</label>
                        <select id="role" name="role">
                            <option value="USER" <%= !targetUser.isAdmin() ? "selected" : "" %>>USER</option>
                            <option value="ADMIN" <%= targetUser.isAdmin() ? "selected" : "" %>>ADMIN</option>
                        </select>
                    </div>
                <% } %>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Update Details</button>
                <a href="<%= ctx %>/user/show?id=<%= targetUser.getId() %>" class="btn btn-secondary">Show Details</a>
                <a href="<%= ctx %><%= currentUser.isAdmin() ? "/admin/dashboard" : "/user/dashboard" %>" class="btn btn-secondary">
                    Cancel
                </a>
            </div>
        </form>
        <% } %>
    </div>
</div>

</body>
</html>
