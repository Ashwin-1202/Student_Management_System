# Student Management System — Setup & Run Guide

## Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- IntelliJ IDEA or Eclipse (optional)

---

## 1. Database Setup

Open MySQL Workbench or your MySQL client and run:

```sql
SOURCE /path/to/StudentManagementSystem/database/schema.sql;
```

This creates:
- Database: `student_management_system`
- All 10 tables with relationships
- Default admin user: **admin / Admin@123**
- 6 sample departments, 8 courses, 8 students, 5 faculty

---

## 2. Configure Database Credentials

Edit `src/main/java/com/sms/dao/DatabaseConnection.java`:

```java
private static final String HOST     = "localhost";
private static final String PORT     = "3306";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";  // ← change this
```

---

## 3. Build the Project

```bash
cd StudentManagementSystem
mvn clean package -DskipTests
```

This creates two JARs in `target/`:
- `StudentManagementSystem-1.0.0.jar`
- `StudentManagementSystem-1.0.0-jar-with-dependencies.jar` ← use this

---

## 4. Run the Application

```bash
java -jar target/StudentManagementSystem-1.0.0-jar-with-dependencies.jar
```

Or double-click the jar (if file associations are set up).

---

## 5. Login

| Field    | Value      |
|----------|------------|
| Username | `admin`    |
| Password | `Admin@123`|

---

## Project Structure

```
StudentManagementSystem/
├── src/main/java/com/sms/
│   ├── Main.java                    ← Application entry point
│   ├── model/
│   │   ├── Student.java
│   │   ├── Department.java
│   │   ├── Course.java
│   │   ├── Faculty.java
│   │   └── User.java
│   ├── dao/
│   │   ├── DatabaseConnection.java  ← MySQL singleton connection
│   │   ├── StudentDAO.java          ← Student CRUD + search
│   │   ├── AttendanceDAO.java       ← Attendance operations
│   │   └── AllDAOs.java             ← Dept/Course/User/Marks/Fees DAOs
│   ├── controller/
│   │   ├── LoginController.java     ← Auth logic
│   │   └── StudentController.java   ← Student business logic
│   ├── view/
│   │   ├── LoginFrame.java          ← Login screen
│   │   ├── DashboardFrame.java      ← Main window + sidebar nav
│   │   ├── StudentPanel.java        ← Student CRUD panel
│   │   ├── AttendancePanel.java     ← Attendance marking
│   │   ├── MarksPanel.java          ← Marks entry & grades
│   │   ├── DepartmentPanel.java     ← Department CRUD
│   │   └── AllPanels.java           ← Course/Faculty/Fees/Reports/Notif
│   └── utils/
│       ├── UITheme.java             ← Colors, fonts, component factories
│       ├── ValidationUtil.java      ← Input validation helpers
│       └── SessionManager.java      ← Session + audit logging
├── database/
│   └── schema.sql                   ← Full DB schema + sample data
├── pom.xml
└── SETUP.md
```

---

## Modules Overview

| Module         | Features |
|----------------|----------|
| **Login**      | BCrypt auth, show/hide password, session management |
| **Dashboard**  | Live stats cards, recent students table, clock |
| **Students**   | Full CRUD, photo upload, search/filter, soft delete |
| **Attendance** | Daily marking, mark-all, monthly reports, per-subject |
| **Marks**      | Subject-wise entry, auto grade/GPA calc, CGPA display |
| **Departments**| CRUD with HOD info |
| **Courses**    | CRUD with department linking |
| **Faculty**    | CRUD, soft delete |
| **Fees**       | Fee entry, mark paid, receipt numbers, due tracking |
| **Reports**    | CSV export for students/attendance/marks/fees/dept stats |
| **Notifications** | Announcement board with type/target filter |

---

## Security Features

- BCrypt password hashing (cost 10)
- PreparedStatement (SQL injection prevention)
- Session management with audit logs
- Soft-delete (data preserved)
- Input validation (email, phone, required fields)

---

## Adding More Users

```sql
INSERT INTO users (username, password, full_name, email, role)
VALUES ('staff01', '$2a$10$...bcrypt_hash...', 'Staff Name', 'staff@sms.com', 'STAFF');
```

Use an online BCrypt generator or the app's user management to create hashed passwords.

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Run `mvn clean package` to bundle dependencies |
| DB connection refused | Ensure MySQL is running, check port/credentials |
| Blank dashboard stats | Run `schema.sql` to insert sample data |
| Login fails | Default password is `Admin@123` (capital A) |
