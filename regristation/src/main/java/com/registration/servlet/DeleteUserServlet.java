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
 * Allows an Admin to delete a user record (except their own currently logged-in account).
 */
@WebServlet("/admin/delete")
public class DeleteUserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentAdmin = AuthHelper.requireAdmin(request, response);
        if (currentAdmin == null) {
            return;
        }

        Integer targetId = AuthHelper.parsePositiveInt(request.getParameter("id"));
        if (targetId == null) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=invalid");
            return;
        }

        if (targetId == currentAdmin.getId()) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=selfdelete");
            return;
        }

        try {
            boolean deleted = userDAO.deleteUser(targetId);
            response.sendRedirect(request.getContextPath()
                    + (deleted ? "/admin/dashboard?deleted=true" : "/admin/dashboard?error=notfound"));
        } catch (SQLException | IllegalStateException e) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=db");
        }
    }
}
