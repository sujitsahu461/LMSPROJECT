-- ============================================================
-- Library Management System — MySQL Setup Script
-- Run this ONCE before starting the application.
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;

-- 2. Grant privileges (adjust user/password as needed)
-- If using root, skip this block.
-- CREATE USER IF NOT EXISTS 'lms_user'@'localhost' IDENTIFIED BY 'lms_pass';
-- GRANT ALL PRIVILEGES ON library_db.* TO 'lms_user'@'localhost';
-- FLUSH PRIVILEGES;

-- ============================================================
-- NOTE: Hibernate (spring.jpa.hibernate.ddl-auto=update)
--       will auto-create all tables on first startup.
--       You do NOT need to manually create tables.
-- ============================================================

-- Optional: verify the database was created
SHOW DATABASES LIKE 'library_db';
