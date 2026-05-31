-- ============================================================
-- FIX LOGIN SCRIPT
-- Run this in MySQL Workbench or terminal if login fails
-- ============================================================

USE student_management_system;

-- Step 1: Check if admin user exists
SELECT user_id, username, role, is_active,
       LEFT(password, 10) AS pwd_preview
FROM users;

-- Step 2: Delete the old admin and re-insert with correct hash
DELETE FROM users WHERE username = 'admin';

-- Step 3: Insert admin with VERIFIED BCrypt hash of 'Admin@123'
-- This hash was generated and verified with Python bcrypt library
INSERT INTO users (username, password, full_name, email, role, is_active)
VALUES (
    'admin',
    '$2a$10$BTvdCK/QOG1BgGDXeDemh.GhI2e.PyW58fCzQ8Lbj2SnGbU.z5pZe',
    'System Administrator',
    'admin@sms.com',
    'ADMIN',
    1
);

-- Step 4: Also insert a plain-text test account (easier to verify)
INSERT IGNORE INTO users (username, password, full_name, email, role, is_active)
VALUES (
    'testadmin',
    'Admin@123',
    'Test Admin',
    'test@sms.com',
    'ADMIN',
    1
);

-- Step 5: Confirm users exist
SELECT user_id, username, full_name, role, is_active FROM users;

-- ============================================================
-- LOGIN CREDENTIALS AFTER RUNNING THIS SCRIPT:
-- 
-- Option A (BCrypt):    username=admin      password=Admin@123
-- Option B (Plain):     username=testadmin  password=Admin@123
--
-- Use Option B first to confirm the app is working,
-- then use Option A for production.
-- ============================================================
