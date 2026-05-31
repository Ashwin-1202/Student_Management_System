package com.sms.controller;

import com.sms.dao.StudentDAO;
import com.sms.model.Student;
import com.sms.utils.SessionManager;
import com.sms.utils.ValidationUtil;

import java.util.List;

/**
 * Controller mediating between the Student view and DAO.
 */
public class StudentController {

    private final StudentDAO dao = new StudentDAO();

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public boolean addStudent(Student student) {
        if (!validateStudent(student)) return false;
        student.setStudentId(dao.generateStudentId());
        return dao.addStudent(student);
    }

    public boolean updateStudent(Student student) {
        if (!validateStudent(student)) return false;
        return dao.updateStudent(student);
    }

    public boolean deleteStudent(String studentId) {
        if (studentId == null || studentId.isBlank()) return false;
        return dao.deleteStudent(studentId);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public List<Student> getAllStudents() {
        return dao.getAllStudents();
    }

    public List<Student> searchStudents(String id, String name,
                                        String dept, String course, String semester) {
        return dao.searchStudents(
            id == null ? "" : id,
            name == null ? "" : name,
            dept == null ? "" : dept,
            course == null ? "" : course,
            semester == null ? "" : semester
        );
    }

    public Student getStudentById(String id) {
        return dao.getStudentById(id);
    }

    // ── Statistics ────────────────────────────────────────────────────────────

    public int getTotalStudents()  { return dao.getTotalStudents(); }
    public int getMaleStudents()   { return dao.getMaleStudents(); }
    public int getFemaleStudents() { return dao.getFemaleStudents(); }

    public String generateNextId() { return dao.generateStudentId(); }

    // ── Validation ────────────────────────────────────────────────────────────

    private boolean validateStudent(Student s) {
        return ValidationUtil.isNotEmpty(s.getFirstName()) &&
               ValidationUtil.isNotEmpty(s.getLastName())  &&
               ValidationUtil.isNotEmpty(s.getGender())    &&
               (s.getEmail() == null || s.getEmail().isBlank() || ValidationUtil.isValidEmail(s.getEmail())) &&
               (s.getPhone() == null || s.getPhone().isBlank() || ValidationUtil.isValidPhone(s.getPhone()));
    }
}
