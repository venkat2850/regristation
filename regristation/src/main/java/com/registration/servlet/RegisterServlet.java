package com.registration.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.registration.dao.UserDAO;
import com.registration.model.User;
import com.registration.util.AuthHelper;
import com.registration.util.HtmlUtil;
import com.registration.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles new user registration (and optional user creation by an Admin).
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String fullName = HtmlUtil.trimToEmpty(request.getParameter("fullName"));
        String email = HtmlUtil.trimToEmpty(request.getParameter("email"));
        String phone = HtmlUtil.trimToEmpty(request.getParameter("phone"));
        String city = HtmlUtil.trimToEmpty(request.getParameter("city"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        User currentUser = AuthHelper.getCurrentUser(request);
        String requestedRole = HtmlUtil.trimToEmpty(request.getParameter("role"));
        String role = "ADMIN".equalsIgnoreCase(requestedRole) ? "ADMIN" : "USER";

        String validationError = AuthHelper.validateUserFields(
                fullName, email, phone, city, password, confirmPassword, true);
        if (validationError != null) {
            preserveFormAndForward(request, response, validationError, fullName, email, phone, city, role);
            return;
        }

        try {
            if (userDAO.emailExists(email, null)) {
                preserveFormAndForward(request, response,
                        "An account with this email already exists.", fullName, email, phone, city, role);
                return;
            }

            User newUser = new User(fullName, email, phone, city, PasswordUtil.hashPassword(password), role);
            int createdId = userDAO.createUser(newUser);
            if (createdId <= 0) {
                preserveFormAndForward(request, response,
                        "Registration failed. Please try again.", fullName, email, phone, city, role);
                return;
            }

            if (currentUser != null && currentUser.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?created=true");
            } else {
                response.sendRedirect(request.getContextPath() + "/login?registered=true");
            }
        } catch (SQLException | IllegalStateException e) {
            preserveFormAndForward(request, response,
                    "Database error: " + e.getMessage(), fullName, email, phone, city, role);
        }
    }

    private void preserveFormAndForward(
            HttpServletRequest request,
            HttpServletResponse response,
            String error,
            String fullName,
            String email,
            String phone,
            String city,
            String role) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);
        request.setAttribute("city", city);
        request.setAttribute("role", role);
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
}
