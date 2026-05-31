package com.sms.model;

import java.util.Date;

/**
 * Model class representing a Student entity.
 */
public class Student {

    // ── Personal Information ──────────────────────────────────────────────────
    private String studentId;
    private String firstName;
    private String lastName;
    private String gender;
    private Date   dob;
    private String bloodGroup;
    private String nationality;

    // ── Contact Information ───────────────────────────────────────────────────
    private String phone;
    private String email;
    private String address;
    private String city;
    private String state;
    private String zipCode;

    // ── Academic Information ──────────────────────────────────────────────────
    private String rollNumber;
    private int    departmentId;
    private String departmentName;
    private int    courseId;
    private String courseName;
    private int    year;
    private int    semester;
    private String section;
    private Date   admissionDate;

    // ── Guardian Information ──────────────────────────────────────────────────
    private String parentName;
    private String parentPhone;
    private String parentOccupation;
    private String emergencyContact;

    // ── Misc ──────────────────────────────────────────────────────────────────
    private byte[] photo;
    private boolean active;

    // ── Constructors ──────────────────────────────────────────────────────────
    public Student() {}

    public Student(String studentId, String firstName, String lastName, String gender,
                   int departmentId, int courseId, int semester) {
        this.studentId    = studentId;
        this.firstName    = firstName;
        this.lastName     = lastName;
        this.gender       = gender;
        this.departmentId = departmentId;
        this.courseId     = courseId;
        this.semester     = semester;
    }

    // ── Derived helpers ───────────────────────────────────────────────────────
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public String getStudentId()              { return studentId; }
    public void   setStudentId(String v)      { this.studentId = v; }

    public String getFirstName()              { return firstName; }
    public void   setFirstName(String v)      { this.firstName = v; }

    public String getLastName()               { return lastName; }
    public void   setLastName(String v)       { this.lastName = v; }

    public String getGender()                 { return gender; }
    public void   setGender(String v)         { this.gender = v; }

    public Date   getDob()                    { return dob; }
    public void   setDob(Date v)              { this.dob = v; }

    public String getBloodGroup()             { return bloodGroup; }
    public void   setBloodGroup(String v)     { this.bloodGroup = v; }

    public String getNationality()            { return nationality; }
    public void   setNationality(String v)    { this.nationality = v; }

    public String getPhone()                  { return phone; }
    public void   setPhone(String v)          { this.phone = v; }

    public String getEmail()                  { return email; }
    public void   setEmail(String v)          { this.email = v; }

    public String getAddress()                { return address; }
    public void   setAddress(String v)        { this.address = v; }

    public String getCity()                   { return city; }
    public void   setCity(String v)           { this.city = v; }

    public String getState()                  { return state; }
    public void   setState(String v)          { this.state = v; }

    public String getZipCode()                { return zipCode; }
    public void   setZipCode(String v)        { this.zipCode = v; }

    public String getRollNumber()             { return rollNumber; }
    public void   setRollNumber(String v)     { this.rollNumber = v; }

    public int    getDepartmentId()           { return departmentId; }
    public void   setDepartmentId(int v)      { this.departmentId = v; }

    public String getDepartmentName()         { return departmentName; }
    public void   setDepartmentName(String v) { this.departmentName = v; }

    public int    getCourseId()               { return courseId; }
    public void   setCourseId(int v)          { this.courseId = v; }

    public String getCourseName()             { return courseName; }
    public void   setCourseName(String v)     { this.courseName = v; }

    public int    getYear()                   { return year; }
    public void   setYear(int v)              { this.year = v; }

    public int    getSemester()               { return semester; }
    public void   setSemester(int v)          { this.semester = v; }

    public String getSection()                { return section; }
    public void   setSection(String v)        { this.section = v; }

    public Date   getAdmissionDate()          { return admissionDate; }
    public void   setAdmissionDate(Date v)    { this.admissionDate = v; }

    public String getParentName()             { return parentName; }
    public void   setParentName(String v)     { this.parentName = v; }

    public String getParentPhone()            { return parentPhone; }
    public void   setParentPhone(String v)    { this.parentPhone = v; }

    public String getParentOccupation()       { return parentOccupation; }
    public void   setParentOccupation(String v){ this.parentOccupation = v; }

    public String getEmergencyContact()       { return emergencyContact; }
    public void   setEmergencyContact(String v){ this.emergencyContact = v; }

    public byte[] getPhoto()                  { return photo; }
    public void   setPhoto(byte[] v)          { this.photo = v; }

    public boolean isActive()                 { return active; }
    public void    setActive(boolean v)       { this.active = v; }

    @Override
    public String toString() {
        return "Student{id='" + studentId + "', name='" + getFullName() + "'}";
    }
}
