package com.sms.model;

/**
 * Model class representing a Course.
 */
public class Course {
    private int    courseId;
    private String courseCode;
    private String courseName;
    private int    departmentId;
    private String departmentName;
    private int    durationYears;
    private int    credits;
    private String description;

    public Course() {}

    public Course(int id, String code, String name) {
        this.courseId   = id;
        this.courseCode = code;
        this.courseName = name;
    }

    public int    getCourseId()               { return courseId; }
    public void   setCourseId(int v)          { this.courseId = v; }
    public String getCourseCode()             { return courseCode; }
    public void   setCourseCode(String v)     { this.courseCode = v; }
    public String getCourseName()             { return courseName; }
    public void   setCourseName(String v)     { this.courseName = v; }
    public int    getDepartmentId()           { return departmentId; }
    public void   setDepartmentId(int v)      { this.departmentId = v; }
    public String getDepartmentName()         { return departmentName; }
    public void   setDepartmentName(String v) { this.departmentName = v; }
    public int    getDurationYears()          { return durationYears; }
    public void   setDurationYears(int v)     { this.durationYears = v; }
    public int    getCredits()                { return credits; }
    public void   setCredits(int v)           { this.credits = v; }
    public String getDescription()            { return description; }
    public void   setDescription(String v)    { this.description = v; }

    @Override public String toString()        { return courseCode + " - " + courseName; }
}
