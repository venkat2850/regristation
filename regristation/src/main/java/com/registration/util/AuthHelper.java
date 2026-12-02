package com.registration.util;

import java.io.IOException;
import java.util.regex.Pattern;

import com.registration.model.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Shared authentication, authorization, and input validation helpers for servlets.
 */
public final class AuthHelper {

    public static final String SESSION_USER = "currentUser";
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-() ]{7,20}$");

    private AuthHelper() {
    }

    public static User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(SESSION_USER);
        return (attr instanceof User) ? (User) attr : null;
    }

    public static User requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login?error=session");
            return null;
        }
        return currentUser;
    }

    public static User requireAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/admin-login?error=session");
            return null;
        }
        if (!currentUser.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/user/dashboard?error=unauthorized");
            return null;
        }
        return currentUser;
    }

    public static boolean canManageUser(User currentUser, int targetUserId) {
        return currentUser != null && (currentUser.isAdmin() || currentUser.getId() == targetUserId);
    }

    public static Integer parsePositiveInt(String raw) {
        if (HtmlUtil.isBlank(raw)) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String validateUserFields(
            String fullName,
            String email,
            String phone,
            String city,
            String password,
            String confirmPassword,
            boolean passwordRequired) {

        if (HtmlUtil.isBlank(fullName) || fullName.trim().length() < 2) {
            return "Full name must be at least 2 characters.";
        }
        if (HtmlUtil.isBlank(email) || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return "Please enter a valid email address.";
        }
        if (HtmlUtil.isBlank(phone) || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            return "Please enter a valid phone number (7 to 20 digits).";
        }
        if (HtmlUtil.isBlank(city) || city.trim().length() < 2) {
            return "City must be at least 2 characters.";
        }
        boolean hasPassword = !HtmlUtil.isBlank(password);
        if (passwordRequired && !hasPassword) {
            return "Password is required.";
        }
        if (hasPassword) {
            if (password.length() < 6) {
                return "Password must be at least 6 characters long.";
            }
            if (!password.equals(confirmPassword)) {
                return "Password and Confirm Password do not match.";
            }
        }
        return null;
    }
}
