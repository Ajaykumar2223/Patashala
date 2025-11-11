-- create_mysql_dev.sql
-- Run this as a MySQL user with privilege to create databases (e.g., root)

CREATE DATABASE IF NOT EXISTS `patashala` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create a dedicated dev user (adjust password as needed)
CREATE USER IF NOT EXISTS 'patashala_user'@'localhost' IDENTIFIED BY 'patashala_pass';
GRANT ALL PRIVILEGES ON `patashala`.* TO 'patashala_user'@'localhost';
FLUSH PRIVILEGES;

-- If you prefer to use root, skip creating the user and update application.properties accordingly.
