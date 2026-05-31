package com.sms.utils;

import com.sms.dao.DatabaseConnection;
import com.sms.model.User;

import java.sql.*;
import java.util.logging.*;

/**
 * Singleton session manager — holds the currently logged-in user.
 */
public class SessionManager {

    private static SessionManager instance;
    private User currentUser;
    private long loginTime;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
        this.loginTime   = System.currentTimeMillis();
        AuditLogger.log(user.getUserId(), "LOGIN", "users", String.valueOf(user.getUserId()), null, null);
    }

    public void logout() {
        if (currentUser != null) {
            AuditLogger.log(currentUser.getUserId(), "LOGOUT", "users",
                    String.valueOf(currentUser.getUserId()), null, null);
        }
        currentUser = null;
        loginTime   = 0;
    }

    public User getCurrentUser() { return currentUser; }
    public boolean isLoggedIn()  { return currentUser != null; }
    public boolean isAdmin()     { return currentUser != null && "ADMIN".equals(currentUser.getRole()); }
}

/**
 * Audit logger — writes actions to audit_logs table.
 */
class AuditLogger {

    private static final Logger LOGGER = Logger.getLogger(AuditLogger.class.getName());

    public static void log(int userId, String action, String table,
                           String recordId, String oldVal, String newVal) {
        String sql = """
            INSERT INTO audit_logs(user_id,action,table_name,record_id,old_value,new_value)
            VALUES(?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt   (1, userId);
            ps.setString(2, action);
            ps.setString(3, table);
            ps.setString(4, recordId);
            ps.setString(5, oldVal);
            ps.setString(6, newVal);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "AuditLogger failed", e);
        }
    }
}
