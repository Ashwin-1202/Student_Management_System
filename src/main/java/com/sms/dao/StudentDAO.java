package com.sms.dao;

import com.sms.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Student entity.
 * All queries use PreparedStatement to prevent SQL injection.
 */
public class StudentDAO {

    private static final Logger LOGGER = Logger.getLogger(StudentDAO.class.getName());

    // ── Auto-generate next Student ID ─────────────────────────────────────────
    public String generateStudentId() {
        String sql = "SELECT student_id FROM students ORDER BY created_at DESC LIMIT 1";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement  s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {

            if (rs.next()) {
                String last = rs.getString("student_id"); // e.g. SMS2024008
                int num = Integer.parseInt(last.replaceAll("\\D+", "")) + 1;
                return String.format("SMS%d%03d",
                        java.time.Year.now().getValue(),
                        num % 1000);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "generateStudentId error", e);
        }
        return "SMS" + java.time.Year.now().getValue() + "001";
    }

    // ── INSERT ────────────────────────────────────────────────────────────────
    public boolean addStudent(Student s) {
        String sql = """
            INSERT INTO students
              (student_id,first_name,last_name,gender,dob,blood_group,nationality,
               phone,email,address,city,state,zip_code,
               department_id,course_id,roll_number,year,semester,section,admission_date,
               parent_name,parent_phone,parent_occupation,emergency_contact,photo)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1,  s.getStudentId());
            ps.setString(2,  s.getFirstName());
            ps.setString(3,  s.getLastName());
            ps.setString(4,  s.getGender());
            ps.setDate  (5,  s.getDob()           != null ? new java.sql.Date(s.getDob().getTime())           : null);
            ps.setString(6,  s.getBloodGroup());
            ps.setString(7,  s.getNationality());
            ps.setString(8,  s.getPhone());
            ps.setString(9,  s.getEmail());
            ps.setString(10, s.getAddress());
            ps.setString(11, s.getCity());
            ps.setString(12, s.getState());
            ps.setString(13, s.getZipCode());
            ps.setInt   (14, s.getDepartmentId());
            ps.setInt   (15, s.getCourseId());
            ps.setString(16, s.getRollNumber());
            ps.setInt   (17, s.getYear());
            ps.setInt   (18, s.getSemester());
            ps.setString(19, s.getSection());
            ps.setDate  (20, s.getAdmissionDate()  != null ? new java.sql.Date(s.getAdmissionDate().getTime())  : null);
            ps.setString(21, s.getParentName());
            ps.setString(22, s.getParentPhone());
            ps.setString(23, s.getParentOccupation());
            ps.setString(24, s.getEmergencyContact());
            if (s.getPhoto() != null) ps.setBytes(25, s.getPhoto());
            else                      ps.setNull (25, Types.BLOB);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "addStudent error", e);
            return false;
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    public boolean updateStudent(Student s) {
        String sql = """
            UPDATE students SET
              first_name=?,last_name=?,gender=?,dob=?,blood_group=?,nationality=?,
              phone=?,email=?,address=?,city=?,state=?,zip_code=?,
              department_id=?,course_id=?,roll_number=?,year=?,semester=?,section=?,
              admission_date=?,parent_name=?,parent_phone=?,parent_occupation=?,
              emergency_contact=?,photo=?,is_active=?
            WHERE student_id=?
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1,  s.getFirstName());
            ps.setString(2,  s.getLastName());
            ps.setString(3,  s.getGender());
            ps.setDate  (4,  s.getDob() != null ? new java.sql.Date(s.getDob().getTime()) : null);
            ps.setString(5,  s.getBloodGroup());
            ps.setString(6,  s.getNationality());
            ps.setString(7,  s.getPhone());
            ps.setString(8,  s.getEmail());
            ps.setString(9,  s.getAddress());
            ps.setString(10, s.getCity());
            ps.setString(11, s.getState());
            ps.setString(12, s.getZipCode());
            ps.setInt   (13, s.getDepartmentId());
            ps.setInt   (14, s.getCourseId());
            ps.setString(15, s.getRollNumber());
            ps.setInt   (16, s.getYear());
            ps.setInt   (17, s.getSemester());
            ps.setString(18, s.getSection());
            ps.setDate  (19, s.getAdmissionDate() != null ? new java.sql.Date(s.getAdmissionDate().getTime()) : null);
            ps.setString(20, s.getParentName());
            ps.setString(21, s.getParentPhone());
            ps.setString(22, s.getParentOccupation());
            ps.setString(23, s.getEmergencyContact());
            if (s.getPhoto() != null) ps.setBytes(24, s.getPhoto());
            else                      ps.setNull (24, Types.BLOB);
            ps.setInt   (25, s.isActive() ? 1 : 0);
            ps.setString(26, s.getStudentId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updateStudent error", e);
            return false;
        }
    }

    // ── DELETE (soft delete) ──────────────────────────────────────────────────
    public boolean deleteStudent(String studentId) {
        String sql = "UPDATE students SET is_active = 0 WHERE student_id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "deleteStudent error", e);
            return false;
        }
    }

    // ── GET ALL ───────────────────────────────────────────────────────────────
    public List<Student> getAllStudents() {
        return searchStudents("", "", "", "", "");
    }

    // ── SEARCH ────────────────────────────────────────────────────────────────
    public List<Student> searchStudents(String id, String name, String dept,
                                        String course, String semester) {
        List<Student> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT s.*,
                   d.department_name,
                   c.course_name
            FROM   students s
            LEFT JOIN departments d ON s.department_id = d.department_id
            LEFT JOIN courses      c ON s.course_id     = c.course_id
            WHERE  s.is_active = 1
            """);

        List<Object> params = new ArrayList<>();

        if (!id.isBlank()) {
            sql.append(" AND s.student_id LIKE ?");
            params.add("%" + id + "%");
        }
        if (!name.isBlank()) {
            sql.append(" AND CONCAT(s.first_name,' ',s.last_name) LIKE ?");
            params.add("%" + name + "%");
        }
        if (!dept.isBlank()) {
            sql.append(" AND d.department_name LIKE ?");
            params.add("%" + dept + "%");
        }
        if (!course.isBlank()) {
            sql.append(" AND c.course_name LIKE ?");
            params.add("%" + course + "%");
        }
        if (!semester.isBlank()) {
            sql.append(" AND s.semester = ?");
            try { params.add(Integer.parseInt(semester)); }
            catch (NumberFormatException ignored) {}
        }
        sql.append(" ORDER BY s.created_at DESC");

        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "searchStudents error", e);
        }
        return list;
    }

    // ── GET BY ID ─────────────────────────────────────────────────────────────
    public Student getStudentById(String studentId) {
        String sql = """
            SELECT s.*,
                   d.department_name,
                   c.course_name
            FROM   students s
            LEFT JOIN departments d ON s.department_id = d.department_id
            LEFT JOIN courses      c ON s.course_id     = c.course_id
            WHERE  s.student_id = ?
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "getStudentById error", e);
        }
        return null;
    }

    // ── STATISTICS ────────────────────────────────────────────────────────────
    public int getTotalStudents()  { return countWhere("is_active = 1"); }
    public int getMaleStudents()   { return countWhere("is_active = 1 AND gender = 'Male'"); }
    public int getFemaleStudents() { return countWhere("is_active = 1 AND gender = 'Female'"); }

    private int countWhere(String where) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement  s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM students WHERE " + where)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "countWhere error", e);
        }
        return 0;
    }

    // ── ROW MAPPER ────────────────────────────────────────────────────────────
    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId      (rs.getString("student_id"));
        s.setFirstName      (rs.getString("first_name"));
        s.setLastName       (rs.getString("last_name"));
        s.setGender         (rs.getString("gender"));
        s.setDob            (rs.getDate  ("dob"));
        s.setBloodGroup     (rs.getString("blood_group"));
        s.setNationality    (rs.getString("nationality"));
        s.setPhone          (rs.getString("phone"));
        s.setEmail          (rs.getString("email"));
        s.setAddress        (rs.getString("address"));
        s.setCity           (rs.getString("city"));
        s.setState          (rs.getString("state"));
        s.setZipCode        (rs.getString("zip_code"));
        s.setDepartmentId   (rs.getInt   ("department_id"));
        s.setDepartmentName (rs.getString("department_name"));
        s.setCourseId       (rs.getInt   ("course_id"));
        s.setCourseName     (rs.getString("course_name"));
        s.setRollNumber     (rs.getString("roll_number"));
        s.setYear           (rs.getInt   ("year"));
        s.setSemester       (rs.getInt   ("semester"));
        s.setSection        (rs.getString("section"));
        s.setAdmissionDate  (rs.getDate  ("admission_date"));
        s.setParentName     (rs.getString("parent_name"));
        s.setParentPhone    (rs.getString("parent_phone"));
        s.setParentOccupation(rs.getString("parent_occupation"));
        s.setEmergencyContact(rs.getString("emergency_contact"));
        s.setPhoto          (rs.getBytes ("photo"));
        s.setActive         (rs.getInt   ("is_active") == 1);
        return s;
    }
}
