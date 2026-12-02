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
 * Validates and persists updates from the Edit User form to MySQL.
 */
@WebServlet("/user/update")
public class UpdateUserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        User currentUser = AuthHelper.requireLogin(request, response);
        if (currentUser == null) {
            return;
        }

        Integer targetId = AuthHelper.parsePositiveInt(request.getParameter("id"));
        if (targetId == null) {
            response.sendRedirect(request.getContextPath()
                    + (currentUser.isAdmin() ? "/admin/dashboard?error=invalid" : "/user/dashboard?error=invalid"));
            return;
        }

        if (!AuthHelper.canManageUser(currentUser, targetId)) {
            response.sendRedirect(request.getContextPath() + "/user/dashboard?error=unauthorized");
            return;
        }

        String fullName = HtmlUtil.trimToEmpty(request.getParameter("fullName"));
        String email = HtmlUtil.trimToEmpty(request.getParameter("email"));
        String phone = HtmlUtil.trimToEmpty(request.getParameter("phone"));
        String city = HtmlUtil.trimToEmpty(request.getParameter("city"));
        String newPassword = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String requestedRole = HtmlUtil.trimToEmpty(request.getParameter("role"));

        try {
            User existingUser = userDAO.findById(targetId);
            if (existingUser == null) {
                response.sendRedirect(request.getContextPath()
                        + (currentUser.isAdmin() ? "/admin/dashboard?error=notfound" : "/user/dashboard?error=notfound"));
                return;
            }

            // Only admins can change roles, and an admin cannot demote themselves if they are the only admin.
            String finalRole = existingUser.getRole();
            if (currentUser.isAdmin() && ("ADMIN".equalsIgnoreCase(requestedRole) || "USER".equalsIgnoreCase(requestedRole))) {
                if (existingUser.isAdmin() && "USER".equalsIgnoreCase(requestedRole) && userDAO.countByRole("ADMIN") <= 1) {
                    forwardWithError(request, response, "Cannot demote the last remaining Admin account.",
                            targetId, fullName, email, phone, city, existingUser.getRole());
                    return;
                }
                finalRole = requestedRole.toUpperCase();
            }

            String validationError = AuthHelper.validateUserFields(
                    fullName, email, phone, city, newPassword, confirmPassword, false);
            if (validationError != null) {
                forwardWithError(request, response, validationError,
                        targetId, fullName, email, phone, city, finalRole);
                return;
            }

            if (userDAO.emailExists(email, targetId)) {
                forwardWithError(request, response, "Another user is already registered with this email address.",
                        targetId, fullName, email, phone, city, finalRole);
                return;
            }

            User updated = new User();
            updated.setId(targetId);
            updated.setFullName(fullName);
            updated.setEmail(email);
            updated.setPhone(phone);
            updated.setCity(city);
            updated.setRole(finalRole);

            boolean updatePassword = !HtmlUtil.isBlank(newPassword);
            if (updatePassword) {
                updated.setPasswordHash(PasswordUtil.hashPassword(newPassword));
            }

            userDAO.updateUser(updated, updatePassword);

            if (currentUser.getId() == targetId) {
                User refreshed = userDAO.findById(targetId);
                if (refreshed != null) {
                    request.getSession().setAttribute(AuthHelper.SESSION_USER, refreshed);
                    currentUser = refreshed;
                }
            }

            String redirectTarget = currentUser.isAdmin()
                    ? "/admin/dashboard?updated=true"
                    : "/user/dashboard?updated=true";
            response.sendRedirect(request.getContextPath() + redirectTarget);
        } catch (SQLException | IllegalStateException e) {
            forwardWithError(request, response, "Database error: " + e.getMessage(),
                    targetId, fullName, email, phone, city, requestedRole);
        }
    }

    private void forwardWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            String error,
            int id,
            String fullName,
            String email,
            String phone,
            String city,
            String role) throws ServletException, IOException {
        User draft = new User();
        draft.setId(id);
        draft.setFullName(fullName);
        draft.setEmail(email);
        draft.setPhone(phone);
        draft.setCity(city);
        draft.setRole(HtmlUtil.isBlank(role) ? "USER" : role);

        request.setAttribute("error", error);
        request.setAttribute("targetUser", draft);
        request.getRequestDispatcher("/edit-user.jsp").forward(request, response);
    }
}
