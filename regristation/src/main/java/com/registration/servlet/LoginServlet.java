package com.registration.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.registration.dao.UserDAO;
import com.registration.model.User;
import com.registration.util.AuthHelper;
import com.registration.util.HtmlUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Authenticates both standard users and administrators.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = AuthHelper.getCurrentUser(request);
        if (currentUser != null) {
            redirectByRole(request, response, currentUser);
            return;
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String email = HtmlUtil.trimToEmpty(request.getParameter("email"));
        String password = request.getParameter("password");
        String loginMode = HtmlUtil.trimToEmpty(request.getParameter("loginMode"));
        String targetJsp = "admin".equalsIgnoreCase(loginMode) ? "/admin-login.jsp" : "/login.jsp";

        if (HtmlUtil.isBlank(email) || HtmlUtil.isBlank(password)) {
            request.setAttribute("error", "Email and password are required.");
            request.setAttribute("email", email);
            request.getRequestDispatcher(targetJsp).forward(request, response);
            return;
        }

        try {
            User user = userDAO.authenticate(email, password);
            if (user == null) {
                request.setAttribute("error", "Invalid email or password.");
                request.setAttribute("email", email);
                request.getRequestDispatcher(targetJsp).forward(request, response);
                return;
            }

            if ("admin".equalsIgnoreCase(loginMode) && !user.isAdmin()) {
                request.setAttribute("error", "Access denied. This account does not have Admin privileges.");
                request.setAttribute("email", email);
                request.getRequestDispatcher("/admin-login.jsp").forward(request, response);
                return;
            }

            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute(AuthHelper.SESSION_USER, user);
            session.setMaxInactiveInterval(30 * 60);

            redirectByRole(request, response, user);
        } catch (SQLException | IllegalStateException e) {
            request.setAttribute("error", "Database error: " + e.getMessage());
            request.setAttribute("email", email);
            request.getRequestDispatcher(targetJsp).forward(request, response);
        }
    }

    private void redirectByRole(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        if (user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/user/dashboard");
        }
    }
}
