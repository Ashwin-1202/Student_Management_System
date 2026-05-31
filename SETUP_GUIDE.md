# COMPLETE SETUP GUIDE — Student Management System

## ✅ QUICK CHECKLIST
- [ ] Java 17+ installed
- [ ] Maven 3.8+ installed
- [ ] MySQL 8.0+ installed and running
- [ ] Database schema imported
- [ ] DB credentials updated in code
- [ ] Project built with Maven
- [ ] Application launched

---

## STEP 1 — Install Java 17+

### Windows:
1. Go to: https://www.oracle.com/java/technologies/downloads/#java17
2. Download **Windows x64 Installer** (.msi)
3. Run installer → click Next → Finish
4. Verify installation — open Command Prompt and type:
   ```
   java -version
   ```
   You should see: `java version "17.x.x"`

### Alternatively use OpenJDK (free):
- Download from: https://adoptium.net/
- Choose **Java 17 (LTS)** → Windows x64 .msi

---

## STEP 2 — Install Maven

1. Go to: https://maven.apache.org/download.cgi
2. Download **Binary zip archive** (e.g., apache-maven-3.9.x-bin.zip)
3. Extract to `C:\Program Files\Apache\maven`
4. Add to System PATH:
   - Right-click **This PC** → Properties → Advanced → Environment Variables
   - Under **System Variables** → find `Path` → click Edit → New
   - Add: `C:\Program Files\Apache\maven\bin`
5. Verify:
   ```
   mvn -version
   ```
   You should see: `Apache Maven 3.x.x`

---

## STEP 3 — Install MySQL 8.0

1. Go to: https://dev.mysql.com/downloads/installer/
2. Download **mysql-installer-community** (the large ~300MB file, NOT web version)
3. Run the installer
4. Choose **Developer Default** setup type → Next
5. Click **Execute** to install all components
6. On the configuration screen:
   - Config Type: **Development Computer**
   - Port: **3306** (default)
   - Set a **root password** — WRITE THIS DOWN (e.g., `root123`)
   - Authentication: choose **Use Legacy Authentication** (easier for Java JDBC)
7. Complete installation
8. Verify MySQL is running:
   - Open **MySQL Workbench** (installed with MySQL)
   - Connect to `localhost:3306` with user `root` and your password

---

## STEP 4 — Create the Database

### Option A — Using MySQL Workbench (Recommended):
1. Open MySQL Workbench
2. Click the `+` icon next to **MySQL Connections**
3. Set Hostname: `localhost`, Port: `3306`, Username: `root`
4. Click **Test Connection** → enter password → OK
5. Double-click the connection to open it
6. Click **File** → **Open SQL Script**
7. Navigate to your project folder → `database/schema.sql` → Open
8. Click the **⚡ (Execute All)** button (or press Ctrl+Shift+Enter)
9. You should see: `8 sample students inserted`, `6 departments`, etc.

### Option B — Using Command Line:
```bash
mysql -u root -p < C:\path\to\StudentManagementSystem\database\schema.sql
```
Enter your root password when prompted.

### Verify database was created:
In MySQL Workbench, run:
```sql
USE student_management_system;
SHOW TABLES;
SELECT username, role FROM users;
```
You should see 10 tables and 2 users (`admin`, `testadmin`).

---

## STEP 5 — Fix the Login (IMPORTANT!)

The original schema had a wrong password hash. **Run the fix script:**

### In MySQL Workbench:
1. File → Open SQL Script → select `database/fix_login.sql`
2. Click Execute (⚡)
3. Confirm you see both users in the output

### Or run manually:
```sql
USE student_management_system;
DELETE FROM users WHERE username = 'admin';
INSERT INTO users (username, password, full_name, email, role, is_active)
VALUES (
    'admin',
    '$2a$10$BTvdCK/QOG1BgGDXeDemh.GhI2e.PyW58fCzQ8Lbj2SnGbU.z5pZe',
    'System Administrator', 'admin@sms.com', 'ADMIN', 1
);
INSERT IGNORE INTO users (username, password, full_name, email, role, is_active)
VALUES ('testadmin', 'Admin@123', 'Test Admin', 'test@sms.com', 'ADMIN', 1);
```

---

## STEP 6 — Update Database Credentials in Code

Open the file:
```
src/main/java/com/sms/dao/DatabaseConnection.java
```

Find these lines and update your password:
```java
private static final String HOST     = "localhost";
private static final String PORT     = "3306";
private static final String USERNAME = "root";
private static final String PASSWORD = "";   // ← PUT YOUR MySQL ROOT PASSWORD HERE
```

Example if your password is `root123`:
```java
private static final String PASSWORD = "root123";
```

**Save the file.**

---

## STEP 7 — Build the Project

Open a terminal/Command Prompt in the project folder:
```bash
cd C:\path\to\StudentManagementSystem
mvn clean package -DskipTests
```

This will:
- Download all dependencies (BCrypt, FlatLaf, MySQL JDBC, etc.) — needs internet
- Compile all Java files
- Create a runnable JAR in the `target/` folder

Expected output at the end:
```
[INFO] BUILD SUCCESS
```

If you see `BUILD FAILURE`, check:
- Is Maven installed correctly? (`mvn -version`)
- Is Java 17 installed? (`java -version`)
- Do you have internet connection? (for downloading dependencies)

---

## STEP 8 — Run the Application

### Option A — Double-click JAR:
Navigate to `target/` folder and double-click:
```
StudentManagementSystem-1.0.0-jar-with-dependencies.jar
```

### Option B — Command Line (recommended, shows error messages):
```bash
java -jar target/StudentManagementSystem-1.0.0-jar-with-dependencies.jar
```

---

## STEP 9 — Login

When the login screen appears:

| Field    | Value        |
|----------|--------------|
| Username | `testadmin`  |
| Password | `Admin@123`  |

> **Use `testadmin` first** to confirm everything works. Once confirmed, try `admin` / `Admin@123`.

---

## TROUBLESHOOTING

### ❌ "Invalid credentials" on login
1. Run `database/fix_login.sql` in MySQL Workbench
2. Try username `testadmin` / password `Admin@123`
3. If still failing, verify in MySQL:
   ```sql
   SELECT username, is_active FROM users;
   ```

### ❌ "Cannot connect to database" popup
- Check MySQL is running: Open Services (Windows) → find `MySQL80` → should be Running
- Verify your password in `DatabaseConnection.java` matches your MySQL root password
- Try connecting in Workbench first to confirm credentials work

### ❌ "BUILD FAILURE" during mvn package
- `java -version` → must be 17+
- `mvn -version` → must show 3.x
- Check internet connection (Maven downloads dependencies)
- Try: `mvn clean package -DskipTests -U` (force update)

### ❌ Application opens but shows blank/empty tables
- Make sure `schema.sql` was fully executed (all the INSERT statements)
- Run in MySQL: `SELECT COUNT(*) FROM students;` — should return 8

### ❌ "Access denied for user root"
- Your MySQL root password in `DatabaseConnection.java` is wrong
- Test it in Workbench first, then copy the exact password to the Java file

---

## OPENING IN IntelliJ IDEA

1. Open IntelliJ → **File → Open** → select the `StudentManagementSystem` folder
2. IntelliJ will detect the `pom.xml` and import as Maven project
3. Wait for **Maven sync** to complete (downloads dependencies)
4. Right-click `src/main/java/com/sms/Main.java` → **Run 'Main'**

## OPENING IN Eclipse

1. **File → Import → Maven → Existing Maven Projects**
2. Browse to the `StudentManagementSystem` folder
3. Check the `pom.xml` → Finish
4. Right-click `Main.java` → **Run As → Java Application**
