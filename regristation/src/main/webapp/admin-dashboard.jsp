<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.registration.model.User" %>
<%@ page import="com.registration.util.AuthHelper" %>
<%@ page import="com.registration.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    User currentAdmin = AuthHelper.getCurrentUser(request);
    if (currentAdmin == null || !currentAdmin.isAdmin()) {
        response.sendRedirect(ctx + "/admin-login?error=session");
        return;
    }

    if (request.getAttribute("users") == null && request.getAttribute("error") == null) {
        response.sendRedirect(ctx + "/admin/dashboard");
        return;
    }

    @SuppressWarnings("unchecked")
    List<User> users = (List<User>) request.getAttribute("users");
    String searchQuery = HtmlUtil.escape((String) request.getAttribute("searchQuery"));
    String error = (String) request.getAttribute("error");

    Integer totalCount = (Integer) request.getAttribute("totalCount");
    Integer totalAdmins = (Integer) request.getAttribute("totalAdmins");
    Integer totalRegularUsers = (Integer) request.getAttribute("totalRegularUsers");

    String created = request.getParameter("created");
    String updated = request.getParameter("updated");
    String deleted = request.getParameter("deleted");
    String queryErr = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Registration Portal</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>

<nav class="navbar">
    <div class="navbar-brand">Admin Dashboard</div>
    <div class="navbar-links">
        <span class="navbar-user">Signed in as <strong><%= HtmlUtil.escape(currentAdmin.getFullName()) %></strong></span>
        <a href="<%= ctx %>/admin/dashboard" class="active">All Users</a>
        <a href="<%= ctx %>/register">Add User</a>
        <a href="<%= ctx %>/user/edit?id=<%= currentAdmin.getId() %>">My Profile</a>
        <a href="<%= ctx %>/logout">Logout</a>
    </div>
</nav>

<div class="container">
    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-label">Total Accounts</div>
            <div class="stat-value"><%= totalCount != null ? totalCount : 0 %></div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Registered Users</div>
            <div class="stat-value"><%= totalRegularUsers != null ? totalRegularUsers : 0 %></div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Administrators</div>
            <div class="stat-value"><%= totalAdmins != null ? totalAdmins : 0 %></div>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h1>Registered Users</h1>
            <p>View, edit, update, or remove accounts stored in MySQL (Database: <code>registration</code>, Table: <code>users</code>).</p>
        </div>

        <% if ("true".equals(created)) { %>
            <div class="alert alert-success">New user account created successfully.</div>
        <% } %>
        <% if ("true".equals(updated)) { %>
            <div class="alert alert-success">User details updated successfully.</div>
        <% } %>
        <% if ("true".equals(deleted)) { %>
            <div class="alert alert-success">User record deleted successfully.</div>
        <% } %>
        <% if ("selfdelete".equals(queryErr)) { %>
            <div class="alert alert-error">You cannot delete your own currently logged-in admin account.</div>
        <% } else if ("notfound".equals(queryErr)) { %>
            <div class="alert alert-error">Requested user record was not found.</div>
        <% } else if ("invalid".equals(queryErr)) { %>
            <div class="alert alert-error">Invalid user ID specified.</div>
        <% } else if ("db".equals(queryErr)) { %>
            <div class="alert alert-error">A database error occurred while processing that action.</div>
        <% } %>
        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <div class="toolbar">
            <form action="<%= ctx %>/admin/dashboard" method="get" class="search-form">
                <input type="text" name="q" value="<%= searchQuery %>" placeholder="Search by name, email, phone, or city...">
                <button type="submit" class="btn btn-primary btn-sm">Search</button>
                <% if (!searchQuery.isEmpty()) { %>
                    <a href="<%= ctx %>/admin/dashboard" class="btn btn-secondary btn-sm">Reset</a>
                <% } %>
            </form>
            <a href="<%= ctx %>/register" class="btn btn-admin btn-sm">+ Add New User</a>
        </div>

        <div class="table-responsive">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Full Name</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th>City</th>
                        <th>Role</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                <% if (users == null || users.isEmpty()) { %>
                    <tr>
                        <td colspan="7" style="text-align: center; color: #64748b; padding: 28px;">
                            No user records found.
                        </td>
                    </tr>
                <% } else {
                    for (User u : users) { %>
                    <tr>
                        <td>#<%= u.getId() %></td>
                        <td><strong><%= HtmlUtil.escape(u.getFullName()) %></strong></td>
                        <td><%= HtmlUtil.escape(u.getEmail()) %></td>
                        <td><%= HtmlUtil.escape(u.getPhone()) %></td>
                        <td><%= HtmlUtil.escape(u.getCity()) %></td>
                        <td>
                            <span class="badge <%= u.isAdmin() ? "badge-admin" : "badge-user" %>">
                                <%= HtmlUtil.escape(u.getRole()) %>
                            </span>
                        </td>
                        <td>
                            <div class="actions-cell">
                                <a href="<%= ctx %>/user/show?id=<%= u.getId() %>" class="btn btn-secondary btn-sm">Show</a>
                                <a href="<%= ctx %>/user/edit?id=<%= u.getId() %>" class="btn btn-primary btn-sm">Edit</a>
                                <% if (u.getId() != currentAdmin.getId()) { %>
                                    <form action="<%= ctx %>/admin/delete" method="post" class="inline-form"
                                          onsubmit="return confirm('Delete user <%= HtmlUtil.escape(u.getFullName()) %>?');">
                                        <input type="hidden" name="id" value="<%= u.getId() %>">
                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                    </form>
                                <% } %>
                            </div>
                        </td>
                    </tr>
                <%  }
                } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

</body>
</html>
