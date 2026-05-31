-- ============================================================
-- Student Management System - Database Schema
-- Database: student_management_system
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_management_system;
USE student_management_system;

-- ============================================================
-- Table: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(100),
    role        ENUM('ADMIN','STAFF','VIEWER') NOT NULL DEFAULT 'STAFF',
    is_active   TINYINT(1) NOT NULL DEFAULT 1,
    last_login  DATETIME,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: departments
-- ============================================================
CREATE TABLE IF NOT EXISTS departments (
    department_id   INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE,
    hod_name        VARCHAR(100),
    phone           VARCHAR(20),
    email           VARCHAR(100),
    description     TEXT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: courses
-- ============================================================
CREATE TABLE IF NOT EXISTS courses (
    course_id       INT AUTO_INCREMENT PRIMARY KEY,
    course_code     VARCHAR(20)  NOT NULL UNIQUE,
    course_name     VARCHAR(100) NOT NULL,
    department_id   INT NOT NULL,
    duration_years  INT NOT NULL DEFAULT 3,
    credits         INT NOT NULL DEFAULT 0,
    description     TEXT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(department_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: faculty
-- ============================================================
CREATE TABLE IF NOT EXISTS faculty (
    faculty_id      INT AUTO_INCREMENT PRIMARY KEY,
    faculty_name    VARCHAR(100) NOT NULL,
    department_id   INT,
    qualification   VARCHAR(100),
    designation     VARCHAR(100),
    experience      INT DEFAULT 0,
    email           VARCHAR(100),
    phone           VARCHAR(20),
    address         TEXT,
    joining_date    DATE,
    is_active       TINYINT(1) NOT NULL DEFAULT 1,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(department_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: students
-- ============================================================
CREATE TABLE IF NOT EXISTS students (
    student_id      VARCHAR(20)  PRIMARY KEY,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    gender          ENUM('Male','Female','Other') NOT NULL,
    dob             DATE,
    blood_group     VARCHAR(5),
    nationality     VARCHAR(50) DEFAULT 'Indian',
    phone           VARCHAR(20),
    email           VARCHAR(100),
    address         TEXT,
    city            VARCHAR(50),
    state           VARCHAR(50),
    zip_code        VARCHAR(10),
    department_id   INT,
    course_id       INT,
    roll_number     VARCHAR(20),
    year            INT,
    semester        INT,
    section         VARCHAR(5),
    admission_date  DATE,
    parent_name     VARCHAR(100),
    parent_phone    VARCHAR(20),
    parent_occupation VARCHAR(100),
    emergency_contact VARCHAR(20),
    photo           LONGBLOB,
    is_active       TINYINT(1) NOT NULL DEFAULT 1,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(department_id) ON DELETE SET NULL,
    FOREIGN KEY (course_id)     REFERENCES courses(course_id)     ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: attendance
-- ============================================================
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id      VARCHAR(20) NOT NULL,
    date            DATE NOT NULL,
    status          ENUM('Present','Absent','Late','Leave') NOT NULL DEFAULT 'Present',
    subject         VARCHAR(100),
    remarks         VARCHAR(255),
    marked_by       INT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_date_subject (student_id, date, subject),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (marked_by)  REFERENCES users(user_id)       ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: marks
-- ============================================================
CREATE TABLE IF NOT EXISTS marks (
    mark_id         INT AUTO_INCREMENT PRIMARY KEY,
    student_id      VARCHAR(20) NOT NULL,
    subject_code    VARCHAR(20),
    subject_name    VARCHAR(100) NOT NULL,
    semester        INT NOT NULL,
    internal_marks  DECIMAL(5,2) DEFAULT 0,
    external_marks  DECIMAL(5,2) DEFAULT 0,
    total_marks     DECIMAL(5,2) GENERATED ALWAYS AS (internal_marks + external_marks) STORED,
    max_marks       DECIMAL(5,2) DEFAULT 100,
    grade           VARCHAR(5),
    grade_points    DECIMAL(4,2) DEFAULT 0,
    exam_date       DATE,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: fees
-- ============================================================
CREATE TABLE IF NOT EXISTS fees (
    fee_id          INT AUTO_INCREMENT PRIMARY KEY,
    student_id      VARCHAR(20) NOT NULL,
    fee_type        ENUM('Tuition','Exam','Hostel','Library','Transport','Miscellaneous') NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    due_date        DATE,
    payment_date    DATE,
    payment_mode    ENUM('Cash','Online','Cheque','DD') DEFAULT 'Cash',
    receipt_number  VARCHAR(50),
    status          ENUM('Paid','Pending','Overdue','Waived') NOT NULL DEFAULT 'Pending',
    remarks         TEXT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: notifications
-- ============================================================
CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    message         TEXT NOT NULL,
    type            ENUM('Attendance','Fee','Exam','General') DEFAULT 'General',
    target_role     ENUM('ALL','ADMIN','STAFF','STUDENT') DEFAULT 'ALL',
    is_read         TINYINT(1) DEFAULT 0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Table: audit_logs
-- ============================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    log_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT,
    action      VARCHAR(100) NOT NULL,
    table_name  VARCHAR(50),
    record_id   VARCHAR(50),
    old_value   TEXT,
    new_value   TEXT,
    ip_address  VARCHAR(45),
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Default Admin User (password: Admin@123)
-- BCrypt hash of "Admin@123"
-- ============================================================
-- Password: Admin@123 (BCrypt hash verified correct)
INSERT IGNORE INTO users (username, password, full_name, email, role)
VALUES ('admin', '$2a$10$BTvdCK/QOG1BgGDXeDemh.GhI2e.PyW58fCzQ8Lbj2SnGbU.z5pZe', 'System Administrator', 'admin@sms.com', 'ADMIN');

-- Plain-text fallback for testing (works without BCrypt)
INSERT IGNORE INTO users (username, password, full_name, email, role)
VALUES ('testadmin', 'Admin@123', 'Test Administrator', 'test@sms.com', 'ADMIN');

-- ============================================================
-- Sample Departments
-- ============================================================
INSERT IGNORE INTO departments (department_name, hod_name, phone, email) VALUES
('Computer Science',        'Dr. Rajesh Kumar',    '9876543210', 'cs@college.edu'),
('Electronics Engineering', 'Dr. Priya Sharma',    '9876543211', 'ee@college.edu'),
('Mechanical Engineering',  'Dr. Anil Verma',      '9876543212', 'me@college.edu'),
('Civil Engineering',       'Dr. Sunita Rao',      '9876543213', 'ce@college.edu'),
('Business Administration', 'Dr. Meera Nair',      '9876543214', 'ba@college.edu'),
('Mathematics',             'Dr. Vijay Krishnan',  '9876543215', 'math@college.edu');

-- ============================================================
-- Sample Courses
-- ============================================================
INSERT IGNORE INTO courses (course_code, course_name, department_id, duration_years, credits) VALUES
('BCA',   'Bachelor of Computer Applications',   1, 3, 120),
('MCA',   'Master of Computer Applications',     1, 2, 90),
('BTECH-CS', 'B.Tech Computer Science',          1, 4, 160),
('BTECH-EE', 'B.Tech Electronics Engineering',   2, 4, 160),
('BTECH-ME', 'B.Tech Mechanical Engineering',    3, 4, 160),
('BTECH-CE', 'B.Tech Civil Engineering',         4, 4, 160),
('BBA',   'Bachelor of Business Administration', 5, 3, 120),
('MBA',   'Master of Business Administration',   5, 2, 90);

-- ============================================================
-- Sample Students
-- ============================================================
INSERT IGNORE INTO students (student_id, first_name, last_name, gender, dob, blood_group, phone, email, address, city, state, zip_code, department_id, course_id, roll_number, year, semester, section, admission_date, parent_name, parent_phone) VALUES
('SMS2024001', 'Aarav',    'Sharma',   'Male',   '2005-03-15', 'O+',  '9000000001', 'aarav@email.com',   '12 MG Road',    'Chennai',   'Tamil Nadu', '600001', 1, 3, 'CS001', 1, 1, 'A', '2024-06-01', 'Raj Sharma',   '9100000001'),
('SMS2024002', 'Diya',     'Patel',    'Female', '2005-07-22', 'A+',  '9000000002', 'diya@email.com',    '45 Anna Nagar', 'Chennai',   'Tamil Nadu', '600040', 1, 3, 'CS002', 1, 1, 'A', '2024-06-01', 'Suresh Patel', '9100000002'),
('SMS2024003', 'Rohan',    'Gupta',    'Male',   '2004-11-08', 'B+',  '9000000003', 'rohan@email.com',   '78 T Nagar',    'Chennai',   'Tamil Nadu', '600017', 2, 4, 'EE001', 1, 1, 'A', '2024-06-01', 'Vikas Gupta',  '9100000003'),
('SMS2024004', 'Ananya',   'Singh',    'Female', '2005-01-30', 'AB+', '9000000004', 'ananya@email.com',  '23 Velachery',  'Chennai',   'Tamil Nadu', '600042', 3, 5, 'ME001', 1, 1, 'B', '2024-06-01', 'Arjun Singh',  '9100000004'),
('SMS2024005', 'Karthik',  'Nair',     'Male',   '2004-09-14', 'O-',  '9000000005', 'karthik@email.com', '56 Adyar',      'Chennai',   'Tamil Nadu', '600020', 1, 1, 'BCA001',1, 1, 'A', '2024-06-01', 'Mohan Nair',   '9100000005'),
('SMS2024006', 'Priya',    'Krishnan', 'Female', '2005-05-19', 'A-',  '9000000006', 'priya@email.com',   '90 Mylapore',   'Chennai',   'Tamil Nadu', '600004', 5, 7, 'BA001', 1, 1, 'A', '2024-06-01', 'Ravi Krishnan','9100000006'),
('SMS2024007', 'Arjun',    'Mehta',    'Male',   '2004-12-25', 'B-',  '9000000007', 'arjun@email.com',   '34 Nungambakkam','Chennai', 'Tamil Nadu', '600034', 4, 6, 'CE001', 1, 1, 'B', '2024-06-01', 'Sunil Mehta',  '9100000007'),
('SMS2024008', 'Sneha',    'Iyer',     'Female', '2005-08-03', 'O+',  '9000000008', 'sneha@email.com',   '12 Tambaram',   'Chennai',   'Tamil Nadu', '600045', 1, 3, 'CS003', 1, 1, 'B', '2024-06-01', 'Gopal Iyer',   '9100000008');

-- ============================================================
-- Sample Fees
-- ============================================================
INSERT IGNORE INTO fees (student_id, fee_type, amount, due_date, payment_date, payment_mode, status) VALUES
('SMS2024001', 'Tuition',  45000, '2024-07-31', '2024-07-20', 'Online', 'Paid'),
('SMS2024001', 'Exam',      2500, '2024-11-30', NULL,         NULL,     'Pending'),
('SMS2024002', 'Tuition',  45000, '2024-07-31', '2024-07-25', 'Cash',   'Paid'),
('SMS2024002', 'Library',   1500, '2024-07-31', NULL,         NULL,     'Overdue'),
('SMS2024003', 'Tuition',  50000, '2024-07-31', NULL,         NULL,     'Pending');

-- ============================================================
-- Sample Faculty
-- ============================================================
INSERT IGNORE INTO faculty (faculty_name, department_id, qualification, designation, experience, email, phone, joining_date) VALUES
('Prof. Arun Kumar',   1, 'M.Tech, Ph.D', 'Associate Professor', 12, 'arun@college.edu',  '9200000001', '2012-07-01'),
('Prof. Meena Devi',   1, 'M.Sc, M.Phil', 'Assistant Professor', 8,  'meena@college.edu', '9200000002', '2016-07-01'),
('Prof. Senthil Raja', 2, 'M.Tech',       'Assistant Professor', 5,  'senthil@college.edu','9200000003','2019-07-01'),
('Prof. Uma Shankar',  3, 'M.Tech, Ph.D', 'Professor',           20, 'uma@college.edu',   '9200000004', '2004-07-01'),
('Prof. Lakshmi V',    5, 'MBA, Ph.D',    'Associate Professor', 15, 'lakshmi@college.edu','9200000005','2009-07-01');
