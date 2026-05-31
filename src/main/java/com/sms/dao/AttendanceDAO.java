package com.sms.dao;

import java.sql.*;
import java.util.*;
import java.util.logging.*;

/**
 * Data Access Object for Attendance, Department, Course, Faculty, and Fees entities.
 */
public class AttendanceDAO {

    private static final Logger LOGGER = Logger.getLogger(AttendanceDAO.class.getName());

    // ── Mark attendance ───────────────────────────────────────────────────────
    public boolean markAttendance(String studentId, java.sql.Date date,
                                  String status, String subject, int markedBy) {
        String sql = """
            INSERT INTO attendance (student_id, date, status, subject, marked_by)
            VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE status = VALUES(status)
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setDate  (2, date);
            ps.setString(3, status);
            ps.setString(4, subject);
            ps.setInt   (5, markedBy);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "markAttendance error", e);
            return false;
        }
    }

    // ── Attendance percentage for a student ───────────────────────────────────
    public double getAttendancePercentage(String studentId) {
        String sql = """
            SELECT
              COUNT(*) AS total,
              SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) AS present
            FROM attendance
            WHERE student_id = ?
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total   = rs.getInt("total");
                    int present = rs.getInt("present");
                    return total == 0 ? 0 : (present * 100.0 / total);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "getAttendancePercentage error", e);
        }
        return 0;
    }

    // ── Monthly attendance list ───────────────────────────────────────────────
    public List<Object[]> getMonthlyAttendance(String studentId, int year, int month) {
        List<Object[]> rows = new ArrayList<>();
        String sql = """
            SELECT date, status, subject
            FROM   attendance
            WHERE  student_id = ?
              AND  YEAR(date) = ? AND MONTH(date) = ?
            ORDER BY date
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setInt   (2, year);
            ps.setInt   (3, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getDate  ("date"),
                        rs.getString("status"),
                        rs.getString("subject")
                    });
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "getMonthlyAttendance error", e);
        }
        return rows;
    }
}
