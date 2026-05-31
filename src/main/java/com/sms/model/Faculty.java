package com.sms.model;

import java.util.Date;

/**
 * Model class representing a Faculty member.
 */
public class Faculty {
    private int     facultyId;
    private String  facultyName;
    private int     departmentId;
    private String  departmentName;
    private String  qualification;
    private String  designation;
    private int     experience;
    private String  email;
    private String  phone;
    private String  address;
    private Date    joiningDate;
    private boolean active;

    public Faculty() {}

    public int    getFacultyId()              { return facultyId; }
    public void   setFacultyId(int v)         { this.facultyId = v; }
    public String getFacultyName()            { return facultyName; }
    public void   setFacultyName(String v)    { this.facultyName = v; }
    public int    getDepartmentId()           { return departmentId; }
    public void   setDepartmentId(int v)      { this.departmentId = v; }
    public String getDepartmentName()         { return departmentName; }
    public void   setDepartmentName(String v) { this.departmentName = v; }
    public String getQualification()          { return qualification; }
    public void   setQualification(String v)  { this.qualification = v; }
    public String getDesignation()            { return designation; }
    public void   setDesignation(String v)    { this.designation = v; }
    public int    getExperience()             { return experience; }
    public void   setExperience(int v)        { this.experience = v; }
    public String getEmail()                  { return email; }
    public void   setEmail(String v)          { this.email = v; }
    public String getPhone()                  { return phone; }
    public void   setPhone(String v)          { this.phone = v; }
    public String getAddress()                { return address; }
    public void   setAddress(String v)        { this.address = v; }
    public Date   getJoiningDate()            { return joiningDate; }
    public void   setJoiningDate(Date v)      { this.joiningDate = v; }
    public boolean isActive()                 { return active; }
    public void    setActive(boolean v)       { this.active = v; }

    @Override public String toString()        { return facultyName; }
}
