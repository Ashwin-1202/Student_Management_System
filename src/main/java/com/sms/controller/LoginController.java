package com.sms.controller;

import com.sms.dao.DatabaseConnection;
import com.sms.model.User;
import com.sms.utils.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.logging.*;

/**
 * Controller for authentication logic.
 * Supports BCrypt hashed passwords ($2a$, $2b$) and plain-text (for migration/testing).
 */
public class LoginController {

    private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());

    /**
     * Authenticates the user. Returns User on success, null on failure.
     */
    public User login(String username, String password) {
        if (username == null || username.isBlank() ||
            password == null || password.isEmpty()) {
            return null;
        }

        String sql = "SELECT * FROM users WHERE username = ? AND is_active = 1";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String stored = rs.getString("password");
                    boolean ok = checkPassword(password, stored);

                    if (ok) {
                        User user = new User();
                        user.setUserId  (rs.getInt   ("user_id"));
                        user.setUsername(rs.getString("username"));
                        user.setFullName(rs.getString("full_name"));
                        user.setEmail   (rs.getString("email"));
                        user.setRole    (rs.getString("role"));
                        user.setActive  (rs.getInt   ("is_active") == 1);

                        updateLastLogin(user.getUserId(), c);
                        SessionManager.getInstance().login(user);
                        return user;
                    } else {
                        LOGGER.info("Password mismatch for user: " + username);
                    }
                } else {
                    LOGGER.info("No active user found: " + username);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Login DB error", e);
        }
        return null;
    }

    /**
     * Checks password against stored hash or plain text.
     * Handles $2a$ and $2b$ BCrypt prefixes (jBcrypt uses $2a$).
     */
    private boolean checkPassword(String rawPassword, String storedPassword) {
        if (storedPassword == null) return false;

        // BCrypt hash — normalize $2b$ -> $2a$ for jBcrypt compatibility
        if (storedPassword.startsWith("$2")) {
            try {
                // jBcrypt only handles $2a$; replace $2b$ if needed
                String normalized = storedPassword.startsWith("$2b$")
                    ? "$2a$" + storedPassword.substring(4)
                    : storedPassword;
                return BCrypt.checkpw(rawPassword, normalized);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "BCrypt check failed: " + e.getMessage());
                return false;
            }
        }

        // Plain-text comparison (for test accounts / migration)
        return storedPassword.equals(rawPassword);
    }

    private void updateLastLogin(int userId, Connection c) {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET last_login = NOW() WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "updateLastLogin failed", e);
        }
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }
}
