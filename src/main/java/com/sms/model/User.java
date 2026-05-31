package com.sms.model;

import java.util.Date;

/**
 * Model class representing a system User.
 */
public class User {
    private int     userId;
    private String  username;
    private String  password;
    private String  fullName;
    private String  email;
    private String  role;
    private boolean active;
    private Date    lastLogin;
    private Date    createdAt;

    public User() {}

    public int    getUserId()               { return userId; }
    public void   setUserId(int v)          { this.userId = v; }
    public String getUsername()             { return username; }
    public void   setUsername(String v)     { this.username = v; }
    public String getPassword()             { return password; }
    public void   setPassword(String v)     { this.password = v; }
    public String getFullName()             { return fullName; }
    public void   setFullName(String v)     { this.fullName = v; }
    public String getEmail()                { return email; }
    public void   setEmail(String v)        { this.email = v; }
    public String getRole()                 { return role; }
    public void   setRole(String v)         { this.role = v; }
    public boolean isActive()               { return active; }
    public void    setActive(boolean v)     { this.active = v; }
    public Date   getLastLogin()            { return lastLogin; }
    public void   setLastLogin(Date v)      { this.lastLogin = v; }
    public Date   getCreatedAt()            { return createdAt; }
    public void   setCreatedAt(Date v)      { this.createdAt = v; }

    @Override public String toString()      { return username + " (" + role + ")"; }
}
