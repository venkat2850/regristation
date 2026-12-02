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
 * Displays the logged-in user's profile dashboard with Show and Edit/Update options.
 */
@WebServlet("/user/dashboard")
public class UserDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthHelper.requireLogin(request, response);
        if (currentUser == null) {
            return;
        }

        try {
            User freshUser = userDAO.findById(currentUser.getId());
            if (freshUser == null) {
                request.getSession().invalidate();
                response.sendRedirect(request.getContextPath() + "/login?error=session");
                return;
            }
            request.getSession().setAttribute(AuthHelper.SESSION_USER, freshUser);
            request.setAttribute("user", freshUser);
        } catch (SQLException | IllegalStateException e) {
            request.setAttribute("error", "Unable to load profile: " + e.getMessage());
            request.setAttribute("user", currentUser);
        }

        request.getRequestDispatcher("/user-dashboard.jsp").forward(request, response);
    }
}
