package com.registration.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Central MySQL JDBC connection and automatic schema initialization utility.
 * Configured for MySQL 8+ with root/root credentials and Tomcat 10.1.
 */
public final class DBConnection {

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final String DB_NAME = "registration";
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/" + DB_NAME
            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private static volatile boolean initialized = false;

    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "MySQL JDBC Driver not found. Place mysql-connector-j-*.jar inside src/main/webapp/WEB-INF/lib.", e);
        }
    }

    private DBConnection() {
    }

    /**
     * Ensures the database, users table, and default admin account exist.
     */
    public static synchronized void initializeDatabase() throws SQLException {
        if (initialized) {
            return;
        }

        try (Connection serverConn = DriverManager.getConnection(SERVER_URL, DB_USER, DB_PASSWORD);
             Statement stmt = serverConn.createStatement()) {
            stmt.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS " + DB_NAME
                            + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }

        try (Connection dbConn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = dbConn.createStatement()) {
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users ("
                            + "id INT AUTO_INCREMENT PRIMARY KEY, "
                            + "full_name VARCHAR(100) NOT NULL, "
                            + "email VARCHAR(150) NOT NULL UNIQUE, "
                            + "phone VARCHAR(20) NOT NULL, "
                            + "city VARCHAR(100) NOT NULL, "
                            + "password_hash VARCHAR(255) NOT NULL, "
                            + "role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER', "
                            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                            + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                            + ")");

            seedDefaultAdmin(dbConn);
        }

        initialized = true;
    }

    private static void seedDefaultAdmin(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql);
             ResultSet rs = checkPs.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO users (full_name, email, phone, city, password_hash, role) "
                + "VALUES (?, ?, ?, ?, ?, 'ADMIN')";
        try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
            insertPs.setString(1, "System Admin");
            insertPs.setString(2, "admin@example.com");
            insertPs.setString(3, "9999999999");
            insertPs.setString(4, "Admin Office");
            insertPs.setString(5, PasswordUtil.hashPassword("admin123"));
            insertPs.executeUpdate();
        }
    }

    /**
     * Returns an active JDBC connection to the registration database, initializing the schema if needed.
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeDatabase();
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
