package com.registration.listener;

import java.sql.SQLException;

import com.registration.util.DBConnection;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Initializes the MySQL database schema and default admin account when Tomcat starts the app.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DBConnection.initializeDatabase();
            sce.getServletContext().log("MySQL database 'registration' initialized successfully.");
        } catch (SQLException | IllegalStateException e) {
            // Log without crashing deployment; DBConnection will retry on first request and report clearly if still unreachable.
            sce.getServletContext().log("Deferred database initialization: " + e.getMessage(), e);
        }
    }
}
