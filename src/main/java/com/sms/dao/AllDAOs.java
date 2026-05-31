package com.sms.dao;

import com.sms.model.*;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.*;
import java.util.logging.*;

// ════════════════════════════════════════════════════════════════════════════
// DepartmentDAO
// ════════════════════════════════════════════════════════════════════════════
class DepartmentDAO {

    private static final Logger LOG = Logger.getLogger(DepartmentDAO.class.getName());

    public List<Department> getAllDepartments() {
        List<Department> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM departments ORDER BY department_name")) {
            while (rs.next()) {
                Department d = new Department();
                d.setDepartmentId  (rs.getInt   ("department_id"));
                d.setDepartmentName(rs.getString("department_name"));
                d.setHodName       (rs.getString("hod_name"));
                d.setPhone         (rs.getString("phone"));
                d.setEmail         (rs.getString("email"));
                d.setDescription   (rs.getString("description"));
                list.add(d);
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "getAllDepartments", e); }
        return list;
    }

    public boolean addDepartment(Department d) {
        String sql = "INSERT INTO departments(department_name,hod_name,phone,email,description) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getDepartmentName());
            ps.setString(2, d.getHodName());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setString(5, d.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "addDepartment", e); return false; }
    }

    public boolean updateDepartment(Department d) {
        String sql = "UPDATE departments SET department_name=?,hod_name=?,phone=?,email=?,description=? WHERE department_id=?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getDepartmentName());
            ps.setString(2, d.getHodName());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setString(5, d.getDescription());
            ps.setInt   (6, d.getDepartmentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "updateDepartment", e); return false; }
    }

    public boolean deleteDepartment(int id) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM departments WHERE department_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "deleteDepartment", e); return false; }
    }

    public int getTotalDepartments() {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM departments")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { LOG.log(Level.WARNING, "getTotalDepartments", e); }
        return 0;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// CourseDAO
// ════════════════════════════════════════════════════════════════════════════
class CourseDAO {

    private static final Logger LOG = Logger.getLogger(CourseDAO.class.getName());

    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.*,d.department_name FROM courses c LEFT JOIN departments d ON c.department_id=d.department_id ORDER BY c.course_name";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Course co = new Course();
                co.setCourseId      (rs.getInt   ("course_id"));
                co.setCourseCode    (rs.getString("course_code"));
                co.setCourseName    (rs.getString("course_name"));
                co.setDepartmentId  (rs.getInt   ("department_id"));
                co.setDepartmentName(rs.getString("department_name"));
                co.setDurationYears (rs.getInt   ("duration_years"));
                co.setCredits       (rs.getInt   ("credits"));
                co.setDescription   (rs.getString("description"));
                list.add(co);
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "getAllCourses", e); }
        return list;
    }

    public List<Course> getCoursesByDepartment(int deptId) {
        List<Course> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM courses WHERE department_id=? ORDER BY course_name")) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course co = new Course();
                    co.setCourseId  (rs.getInt   ("course_id"));
                    co.setCourseCode(rs.getString("course_code"));
                    co.setCourseName(rs.getString("course_name"));
                    co.setCredits   (rs.getInt   ("credits"));
                    list.add(co);
                }
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "getCoursesByDepartment", e); }
        return list;
    }

    public boolean addCourse(Course co) {
        String sql = "INSERT INTO courses(course_code,course_name,department_id,duration_years,credits,description) VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, co.getCourseCode());
            ps.setString(2, co.getCourseName());
            ps.setInt   (3, co.getDepartmentId());
            ps.setInt   (4, co.getDurationYears());
            ps.setInt   (5, co.getCredits());
            ps.setString(6, co.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "addCourse", e); return false; }
    }

    public boolean updateCourse(Course co) {
        String sql = "UPDATE courses SET course_code=?,course_name=?,department_id=?,duration_years=?,credits=?,description=? WHERE course_id=?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, co.getCourseCode());
            ps.setString(2, co.getCourseName());
            ps.setInt   (3, co.getDepartmentId());
            ps.setInt   (4, co.getDurationYears());
            ps.setInt   (5, co.getCredits());
            ps.setString(6, co.getDescription());
            ps.setInt   (7, co.getCourseId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "updateCourse", e); return false; }
    }

    public boolean deleteCourse(int id) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE course_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "deleteCourse", e); return false; }
    }

    public int getTotalCourses() {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM courses")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { LOG.log(Level.WARNING, "getTotalCourses", e); }
        return 0;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// UserDAO
// ════════════════════════════════════════════════════════════════════════════
class UserDAO {

    private static final Logger LOG = Logger.getLogger(UserDAO.class.getName());

    public User authenticate(String username, String rawPassword) {
        String sql = "SELECT * FROM users WHERE username=? AND is_active=1";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String stored = rs.getString("password");
                    // Support both BCrypt and plain (demo) passwords
                    boolean ok = stored.startsWith("$2") ?
                        BCrypt.checkpw(rawPassword, stored) :
                        stored.equals(rawPassword);
                    if (ok) {
                        updateLastLogin(rs.getInt("user_id"));
                        return mapUser(rs);
                    }
                }
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "authenticate error", e); }
        return null;
    }

    public boolean addUser(User u, String rawPassword) {
        String hash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
        String sql  = "INSERT INTO users(username,password,full_name,email,role) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, hash);
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "addUser error", e); return false; }
    }

    private void updateLastLogin(int userId) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE users SET last_login=NOW() WHERE user_id=?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) { LOG.log(Level.WARNING, "updateLastLogin", e); }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId  (rs.getInt   ("user_id"));
        u.setUsername(rs.getString("username"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail   (rs.getString("email"));
        u.setRole    (rs.getString("role"));
        u.setActive  (rs.getInt   ("is_active") == 1);
        return u;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// MarksDAO
// ════════════════════════════════════════════════════════════════════════════
class MarksDAO {

    private static final Logger LOG = Logger.getLogger(MarksDAO.class.getName());

    public boolean addOrUpdateMarks(String studentId, String subjectCode,
                                    String subjectName, int semester,
                                    double internal, double external, int maxMarks) {
        String sql = """
            INSERT INTO marks(student_id,subject_code,subject_name,semester,
                              internal_marks,external_marks,max_marks,grade,grade_points)
            VALUES(?,?,?,?,?,?,?,?,?)
            ON DUPLICATE KEY UPDATE
              internal_marks=VALUES(internal_marks),
              external_marks=VALUES(external_marks),
              grade=VALUES(grade),
              grade_points=VALUES(grade_points)
            """;
        double total = internal + external;
        double pct   = (total / maxMarks) * 100;
        String grade = calcGrade(pct);
        double gp    = calcGradePoints(pct);

        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, subjectCode);
            ps.setString(3, subjectName);
            ps.setInt   (4, semester);
            ps.setDouble(5, internal);
            ps.setDouble(6, external);
            ps.setInt   (7, maxMarks);
            ps.setString(8, grade);
            ps.setDouble(9, gp);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "addOrUpdateMarks", e); return false; }
    }

    public List<Object[]> getMarksByStudent(String studentId) {
        List<Object[]> rows = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM marks WHERE student_id=? ORDER BY semester,subject_name")) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("subject_code"),
                        rs.getString("subject_name"),
                        rs.getInt   ("semester"),
                        rs.getDouble("internal_marks"),
                        rs.getDouble("external_marks"),
                        rs.getDouble("total_marks"),
                        rs.getDouble("max_marks"),
                        rs.getString("grade"),
                        rs.getDouble("grade_points")
                    });
                }
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "getMarksByStudent", e); }
        return rows;
    }

    public double getCGPA(String studentId) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT AVG(grade_points) FROM marks WHERE student_id=?")) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) { LOG.log(Level.WARNING, "getCGPA", e); }
        return 0;
    }

    private String calcGrade(double pct) {
        if (pct >= 90) return "O";
        if (pct >= 80) return "A+";
        if (pct >= 70) return "A";
        if (pct >= 60) return "B+";
        if (pct >= 50) return "B";
        if (pct >= 40) return "C";
        return "F";
    }

    private double calcGradePoints(double pct) {
        if (pct >= 90) return 10;
        if (pct >= 80) return 9;
        if (pct >= 70) return 8;
        if (pct >= 60) return 7;
        if (pct >= 50) return 6;
        if (pct >= 40) return 5;
        return 0;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// FeesDAO
// ════════════════════════════════════════════════════════════════════════════
class FeesDAO {

    private static final Logger LOG = Logger.getLogger(FeesDAO.class.getName());

    public boolean addFee(String studentId, String feeType, double amount,
                          java.sql.Date dueDate, String status) {
        String sql = "INSERT INTO fees(student_id,fee_type,amount,due_date,status) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, feeType);
            ps.setDouble(3, amount);
            ps.setDate  (4, dueDate);
            ps.setString(5, status);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "addFee", e); return false; }
    }

    public boolean markPaid(int feeId, String paymentMode, String receiptNo) {
        String sql = "UPDATE fees SET status='Paid', payment_date=CURDATE(), payment_mode=?, receipt_number=? WHERE fee_id=?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, paymentMode);
            ps.setString(2, receiptNo);
            ps.setInt   (3, feeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "markPaid", e); return false; }
    }

    public List<Object[]> getFeesByStudent(String studentId) {
        List<Object[]> rows = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM fees WHERE student_id=? ORDER BY created_at DESC")) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt   ("fee_id"),
                        rs.getString("fee_type"),
                        rs.getDouble("amount"),
                        rs.getDate  ("due_date"),
                        rs.getDate  ("payment_date"),
                        rs.getString("payment_mode"),
                        rs.getString("receipt_number"),
                        rs.getString("status")
                    });
                }
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "getFeesByStudent", e); }
        return rows;
    }

    public double getTotalDueAmount(String studentId) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT COALESCE(SUM(amount),0) FROM fees WHERE student_id=? AND status IN ('Pending','Overdue')")) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) { LOG.log(Level.WARNING, "getTotalDueAmount", e); }
        return 0;
    }
}
