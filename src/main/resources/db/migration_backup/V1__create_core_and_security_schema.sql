-- ============================================================================
-- V1: Core & Security Schema (Branches, Roles, Users, Permissions, Role-Permissions)
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. Branches Table
IF OBJECT_ID('dbo.branches', 'U') IS NULL
BEGIN
    CREATE TABLE branches (
        id INT IDENTITY(1,1) PRIMARY KEY,
        branch_code VARCHAR(20) NOT NULL UNIQUE,
        branch_name VARCHAR(150) NOT NULL,
        address VARCHAR(500) NULL,
        status BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_BRANCHES_CODE ON branches(branch_code);
    CREATE NONCLUSTERED INDEX IX_BRANCHES_STATUS ON branches(status);
END;

-- 2. Roles Table
IF OBJECT_ID('dbo.roles', 'U') IS NULL
BEGIN
    CREATE TABLE roles (
        id INT IDENTITY(1,1) PRIMARY KEY,
        role_name VARCHAR(100) NOT NULL UNIQUE,
        description VARCHAR(255) NULL,
        status BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_ROLES_NAME ON roles(role_name);
END;

-- 3. Users Table
IF OBJECT_ID('dbo.users', 'U') IS NULL
BEGIN
    CREATE TABLE users (
        id INT IDENTITY(1,1) PRIMARY KEY,
        employee_id VARCHAR(100) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        enabled BIT NOT NULL DEFAULT 1,
        full_name VARCHAR(150) NOT NULL,
        role_id INT NOT NULL,
        branch_id INT NULL,
        password_change_required BIT NOT NULL DEFAULT 0,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),

        CONSTRAINT FK_USERS_ROLE FOREIGN KEY (role_id) REFERENCES roles(id),
        CONSTRAINT FK_USERS_BRANCH FOREIGN KEY (branch_id) REFERENCES branches(id)
    );

    CREATE NONCLUSTERED INDEX IX_USERS_EMPLOYEE_ID ON users(employee_id);
    CREATE NONCLUSTERED INDEX IX_USERS_ROLE_ID ON users(role_id);
    CREATE NONCLUSTERED INDEX IX_USERS_BRANCH_ID ON users(branch_id);
END;

-- 4. Permissions Table
IF OBJECT_ID('dbo.permissions', 'U') IS NULL
BEGIN
    CREATE TABLE permissions (
        id INT IDENTITY(1,1) PRIMARY KEY,
        permission_code VARCHAR(100) NOT NULL UNIQUE,
        permission_name VARCHAR(150) NOT NULL,
        module_name VARCHAR(100) NOT NULL,
        action_type VARCHAR(50) NOT NULL,
        description VARCHAR(255) NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_PERMISSIONS_CODE ON permissions(permission_code);
    CREATE NONCLUSTERED INDEX IX_PERMISSIONS_MODULE ON permissions(module_name);
END;

-- 5. Role-Permissions Junction Table
IF OBJECT_ID('dbo.role_permissions', 'U') IS NULL
BEGIN
    CREATE TABLE role_permissions (
        role_id INT NOT NULL,
        permission_id INT NOT NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        PRIMARY KEY (role_id, permission_id),
        CONSTRAINT FK_ROLE_PERM_ROLE FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
        CONSTRAINT FK_ROLE_PERM_PERM FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
    );

    CREATE NONCLUSTERED INDEX IX_ROLE_PERM_ROLE_ID ON role_permissions(role_id);
    CREATE NONCLUSTERED INDEX IX_ROLE_PERM_PERM_ID ON role_permissions(permission_id);
END;
