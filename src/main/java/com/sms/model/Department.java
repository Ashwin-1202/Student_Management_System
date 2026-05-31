package com.sms.model;

/**
 * Model class representing a Department.
 */
public class Department {
    private int    departmentId;
    private String departmentName;
    private String hodName;
    private String phone;
    private String email;
    private String description;

    public Department() {}

    public Department(int id, String name) {
        this.departmentId   = id;
        this.departmentName = name;
    }

    public int    getDepartmentId()           { return departmentId; }
    public void   setDepartmentId(int v)      { this.departmentId = v; }
    public String getDepartmentName()         { return departmentName; }
    public void   setDepartmentName(String v) { this.departmentName = v; }
    public String getHodName()                { return hodName; }
    public void   setHodName(String v)        { this.hodName = v; }
    public String getPhone()                  { return phone; }
    public void   setPhone(String v)          { this.phone = v; }
    public String getEmail()                  { return email; }
    public void   setEmail(String v)          { this.email = v; }
    public String getDescription()            { return description; }
    public void   setDescription(String v)    { this.description = v; }

    @Override public String toString()        { return departmentName; }
}
