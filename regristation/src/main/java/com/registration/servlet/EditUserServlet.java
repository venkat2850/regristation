package com.registration.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.registration.dao.UserDAO;
import com.registration.model.User;
import com.registration.util.AuthHelper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Loads a user record into the Edit form (Admin can edit any user; regular user can edit their own record).
 */
@WebServlet("/user/edit")
public class EditUserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthHelper.requireLogin(request, response);
        if (currentUser == null) {
            return;
        }

        Integer targetId = AuthHelper.parsePositiveInt(request.getParameter("id"));
        if (targetId == null) {
            targetId = currentUser.getId();
        }

        if (!AuthHelper.canManageUser(currentUser, targetId)) {
            response.sendRedirect(request.getContextPath() + "/user/dashboard?error=unauthorized");
            return;
        }

        try {
            User targetUser = userDAO.findById(targetId);
            if (targetUser == null) {
                String redirectUrl = currentUser.isAdmin() ? "/admin/dashboard?error=notfound" : "/user/dashboard?error=notfound";
                response.sendRedirect(request.getContextPath() + redirectUrl);
                return;
            }
            request.setAttribute("targetUser", targetUser);
            request.getRequestDispatcher("/edit-user.jsp").forward(request, response);
        } catch (SQLException | IllegalStateException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
            request.getRequestDispatcher("/edit-user.jsp").forward(request, response);
        }
    }
}
