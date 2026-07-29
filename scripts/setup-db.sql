-- HaulerHub Phase 1 — local MySQL setup
-- Run as a MySQL user with privileges to create databases.

CREATE DATABASE IF NOT EXISTS haulerhub
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Optional: dedicated local user (adjust password as needed)
-- CREATE USER IF NOT EXISTS 'haulerhub'@'localhost' IDENTIFIED BY 'haulerhub';
-- GRANT ALL PRIVILEGES ON haulerhub.* TO 'haulerhub'@'localhost';
-- FLUSH PRIVILEGES;

USE haulerhub;

-- Tables are created automatically by Hibernate (spring.jpa.hibernate.ddl-auto=update).
-- Seed data (one lot + one slot) is inserted on application startup when missing.
