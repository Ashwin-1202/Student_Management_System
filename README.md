# 🎓 Student Management System

A desktop-based Student Management System built using **Java Swing**, **MySQL**, and **Maven**. The application helps educational institutions manage students, departments, courses, attendance, marks, fees, and user authentication through a centralized interface.

---

## 📌 Features

### 👤 User Management
- Secure login system
- BCrypt password encryption
- Role-based access control
- Session management

### 🎓 Student Management
- Add new students
- Update student information
- Delete student records
- Search and filter students
- Student profile management

### 🏢 Department Management
- Create departments
- Assign HOD information
- Department-wise student organization

### 📚 Course Management
- Course creation and management
- Department-course mapping
- Credit and duration management

### ✅ Attendance Management
- Daily attendance tracking
- Bulk attendance marking
- Monthly attendance reports
- Attendance statistics

### 📝 Marks Management
- Internal and external marks
- Grade calculation
- GPA/CGPA calculation
- Academic performance tracking

### 💰 Fee Management
- Fee collection tracking
- Payment status management
- Receipt generation
- Due amount monitoring

### 🔔 Notifications
- Student notifications
- Academic updates
- Administrative announcements

### 📊 Dashboard
- Student statistics
- Attendance overview
- Department summaries
- Quick access panels

---

# 🛠️ Technologies Used

| Technology | Purpose |
|------------|----------|
| Java 17 | Backend Logic |
| Java Swing | Desktop UI |
| MySQL 8 | Database |
| Maven | Dependency Management |
| JDBC | Database Connectivity |
| BCrypt | Password Security |

---

# 📂 Project Structure

```text
StudentManagementSystem
│
├── database/
│   ├── schema.sql
│   └── fix_login.sql
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/sms/
│       │       ├── controller/
│       │       ├── dao/
│       │       ├── model/
│       │       ├── utils/
│       │       └── view/
│       │
│       └── resources/
│
├── target/
├── pom.xml
└── README.md
```

---

# 🗄️ Database Setup

## 1. Create Database

Open MySQL and execute:

```sql
CREATE DATABASE student_management_system;
USE student_management_system;
```

---

## 2. Import Schema

```bash
mysql -u root -p student_management_system < database/schema.sql
```

Or execute `schema.sql` using MySQL Workbench.

---

## 3. Configure Database Credentials

Edit:

```java
src/main/java/com/sms/dao/DatabaseConnection.java
```

Update:

```java
private static final String URL =
    "jdbc:mysql://localhost:3306/student_management_system";

private static final String USERNAME = "root";

private static final String PASSWORD = "YOUR_MYSQL_PASSWORD";
```

---

# 🚀 Build & Run

## Clean Project

```bash
mvn clean
```

## Build Project

```bash
mvn package -DskipTests
```

## Run Application

```bash
java -jar target/StudentManagementSystem-1.0.0-jar-with-dependencies.jar
```

---

# 🔑 Default Login Credentials

## Administrator

```text
Username: admin
Password: Admin@123
```

---

# 📸 Screenshots

## Login Screen

![Login](screenshots/login.png)

---

## Dashboard

![Dashboard](screenshots/dashboard.png)

---

## Student Management

![Students](screenshots/students.png)

---

## Department Management

![Departments](screenshots/departments.png)

---

## Attendance Management

![Attendance](screenshots/attendance.png)

---

## Marks Management

![Marks](screenshots/marks.png)

---

## Fee Management

![Fees](screenshots/fees.png)

---

# 🔒 Security Features

- BCrypt password hashing
- Prepared Statements
- SQL Injection protection
- Role-based authorization
- Session handling
- Input validation

---

# 📈 Future Enhancements

- PDF Report Generation
- Excel Export
- Email Notifications
- Student Portal
- Faculty Portal
- Online Attendance
- Cloud Deployment
- REST API Integration

---

# 🤝 Contributing

1. Fork the repository
2. Create a feature branch

```bash
git checkout -b feature-name
```

3. Commit changes

```bash
git commit -m "Added feature"
```

4. Push branch

```bash
git push origin feature-name
```

5. Open Pull Request

---

# 👨‍💻 Author

**Ashwin V**

Student Management System developed using Java Swing and MySQL.

---

# ⭐ Support

If you find this project useful, consider giving it a star on GitHub.

```
⭐ Star the repository
🍴 Fork the project
📢 Share with others
```

---
