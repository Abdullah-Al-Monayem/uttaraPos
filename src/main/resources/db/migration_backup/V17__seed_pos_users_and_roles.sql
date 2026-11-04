-- POS Management System - Uttara Bank PLC
-- Migration: V17__seed_pos_users_and_roles.sql
-- Description: Seed initial default users for admin, branch maker, branch checker, and POS Admin

-- 1. Ensure required roles exist
IF NOT EXISTS (SELECT 1 FROM roles WHERE role_name IN ('ADMIN', 'ROLE_ADMIN'))
BEGIN
    INSERT INTO roles (role_name, description, status) VALUES ('ADMIN', 'System Administrator', 1);
END;

IF NOT EXISTS (SELECT 1 FROM roles WHERE role_name IN ('BRANCH_MAKER', 'ROLE_BRANCH_MAKER'))
BEGIN
    INSERT INTO roles (role_name, description, status) VALUES ('BRANCH_MAKER', 'Branch Maker', 1);
END;

IF NOT EXISTS (SELECT 1 FROM roles WHERE role_name IN ('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER'))
BEGIN
    INSERT INTO roles (role_name, description, status) VALUES ('BRANCH_CHECKER', 'Branch Checker', 1);
END;

IF NOT EXISTS (SELECT 1 FROM roles WHERE role_name IN ('CD_ADMIN', 'ROLE_CD_ADMIN'))
BEGIN
    INSERT INTO roles (role_name, description, status) VALUES ('CD_ADMIN', 'POS Admin', 1);
END;

-- 2. Seed Users with default password: 123 ($2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG)

-- A. Admin User (username: admin)
IF NOT EXISTS (SELECT 1 FROM users WHERE employee_id = 'admin')
BEGIN
    INSERT INTO users (employee_id, password, enabled, full_name, role_id, branch_id, password_change_required, failed_login_attempts)
    SELECT 'admin', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'System Administrator', r.id, NULL, 0, 0
    FROM roles r
    WHERE (r.role_name = 'ADMIN' OR r.role_name = 'ROLE_ADMIN');
END;

-- B. Branch Maker User (username: maker)
IF NOT EXISTS (SELECT 1 FROM users WHERE employee_id = 'maker')
BEGIN
    INSERT INTO users (employee_id, password, enabled, full_name, role_id, branch_id, password_change_required, failed_login_attempts)
    SELECT 'maker', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Branch Maker User', r.id, 2, 0, 0
    FROM roles r
    WHERE (r.role_name = 'BRANCH_MAKER' OR r.role_name = 'ROLE_BRANCH_MAKER');
END;

-- C. Branch Checker User (username: checker)
IF NOT EXISTS (SELECT 1 FROM users WHERE employee_id = 'checker')
BEGIN
    INSERT INTO users (employee_id, password, enabled, full_name, role_id, branch_id, password_change_required, failed_login_attempts)
    SELECT 'checker', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Branch Checker User', r.id, 2, 0, 0
    FROM roles r
    WHERE (r.role_name = 'BRANCH_CHECKER' OR r.role_name = 'ROLE_BRANCH_CHECKER');
END;

-- D. POS Admin User (username: posadmin)
IF NOT EXISTS (SELECT 1 FROM users WHERE employee_id = 'posadmin')
BEGIN
    INSERT INTO users (employee_id, password, enabled, full_name, role_id, branch_id, password_change_required, failed_login_attempts)
    SELECT 'posadmin', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'POS Admin Officer', r.id, 1, 0, 0
    FROM roles r
    WHERE (r.role_name = 'CD_ADMIN' OR r.role_name = 'ROLE_CD_ADMIN');
END;
