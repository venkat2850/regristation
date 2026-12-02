package com.registration.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.registration.dao.UserDAO;
import com.registration.model.User;
import com.registration.util.AuthHelper;
import com.registration.util.HtmlUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Displays all registered users for the Admin with search, show, edit, update, and delete actions.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentAdmin = AuthHelper.requireAdmin(request, response);
        if (currentAdmin == null) {
            return;
        }

        String searchQuery = HtmlUtil.trimToEmpty(request.getParameter("q"));
        try {
            List<User> users = userDAO.findAll(searchQuery);
            int totalAdmins = userDAO.countByRole("ADMIN");
            int totalRegularUsers = userDAO.countByRole("USER");

            request.setAttribute("users", users);
            request.setAttribute("searchQuery", searchQuery);
            request.setAttribute("totalAdmins", totalAdmins);
            request.setAttribute("totalRegularUsers", totalRegularUsers);
            request.setAttribute("totalCount", totalAdmins + totalRegularUsers);
        } catch (SQLException | IllegalStateException e) {
            request.setAttribute("error", "Unable to load users: " + e.getMessage());
        }

        request.getRequestDispatcher("/admin-dashboard.jsp").forward(request, response);
    }
}
