package com.registration.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.registration.model.User;
import com.registration.util.DBConnection;
import com.registration.util.HtmlUtil;
import com.registration.util.PasswordUtil;

/**
 * JDBC Data Access Object for CRUD and authentication operations on the users table.
 */
public class UserDAO {

    private static final String SELECT_COLUMNS =
            "id, full_name, email, phone, city, password_hash, role, created_at, updated_at";

    public boolean emailExists(String email, Integer excludeUserId) throws SQLException {
        String sql = excludeUserId == null
                ? "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1"
                : "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) AND id <> ? LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeUserId != null) {
                ps.setInt(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, phone, city, password_hash, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail().toLowerCase());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getCity());
            ps.setString(5, user.getPasswordHash());
            ps.setString(6, "ADMIN".equalsIgnoreCase(user.getRole()) ? "ADMIN" : "USER");

            int affected = ps.executeUpdate();
            if (affected == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    user.setId(id);
                    return id;
                }
            }
            return -1;
        }
    }

    public User authenticate(String email, String plainPassword) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        User user = mapRow(rs);
                        user.setPasswordHash(null);
                        return user;
                    }
                }
            }
        }
        return null;
    }

    public User findById(int id) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users WHERE id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapRow(rs);
                    user.setPasswordHash(null);
                    return user;
                }
            }
        }
        return null;
    }

    public List<User> findAll(String searchQuery) throws SQLException {
        boolean hasSearch = !HtmlUtil.isBlank(searchQuery);
        String sql = hasSearch
                ? "SELECT " + SELECT_COLUMNS + " FROM users "
                  + "WHERE LOWER(full_name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(city) LIKE ? OR phone LIKE ? "
                  + "ORDER BY id DESC"
                : "SELECT " + SELECT_COLUMNS + " FROM users ORDER BY id DESC";

        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasSearch) {
                String pattern = "%" + searchQuery.trim().toLowerCase() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User user = mapRow(rs);
                    user.setPasswordHash(null);
                    users.add(user);
                }
            }
        }
        return users;
    }

    public boolean updateUser(User user, boolean updatePassword) throws SQLException {
        String sql = updatePassword
                ? "UPDATE users SET full_name = ?, email = ?, phone = ?, city = ?, role = ?, password_hash = ? WHERE id = ?"
                : "UPDATE users SET full_name = ?, email = ?, phone = ?, city = ?, role = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail().toLowerCase());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getCity());
            ps.setString(5, "ADMIN".equalsIgnoreCase(user.getRole()) ? "ADMIN" : "USER");
            if (updatePassword) {
                ps.setString(6, user.getPasswordHash());
                ps.setInt(7, user.getId());
            } else {
                ps.setInt(6, user.getId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteUser(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countByRole(String role) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setCity(rs.getString("city"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}
