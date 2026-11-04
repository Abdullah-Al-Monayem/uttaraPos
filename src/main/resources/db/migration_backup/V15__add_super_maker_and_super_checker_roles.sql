-- ============================================================================
-- Flyway Migration V15: Add SUPER_MAKER and SUPER_CHECKER Roles & Permissions
-- Enables Central / Head Office users to make and authorize applications for Any Branch
-- POS Management System - Uttara Bank PLC
-- Database: SQL Server
-- ============================================================================

-- 1. Ensure BRANCH_SELECT and APP_BRANCH_SELECT permissions exist
IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'BRANCH_SELECT')
BEGIN
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('BRANCH_SELECT', 'Select Acquiring Branch', 'Merchant Applications', 'MANAGE', 'Ability to select any acquiring branch when creating applications');
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'APP_BRANCH_SELECT')
BEGIN
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('APP_BRANCH_SELECT', 'Cross-Branch Application Access', 'Merchant Applications', 'MANAGE', 'Ability to access and process applications across all bank branches');
END
GO

-- 2. Create SUPER_MAKER role
IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE role_name = 'SUPER_MAKER' OR role_name = 'ROLE_SUPER_MAKER')
BEGIN
    INSERT INTO dbo.roles (role_name, description, status)
    VALUES ('SUPER_MAKER', 'Super Maker (Central Maker - Any Branch)', 1);
END
GO

-- 3. Create SUPER_CHECKER role
IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE role_name = 'SUPER_CHECKER' OR role_name = 'ROLE_SUPER_CHECKER')
BEGIN
    INSERT INTO dbo.roles (role_name, description, status)
    VALUES ('SUPER_CHECKER', 'Super Checker (Central Checker - Any Branch)', 1);
END
GO

-- 4. Assign permissions to SUPER_MAKER (includes QR_GENERATE)
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE (r.role_name = 'SUPER_MAKER' OR r.role_name = 'ROLE_SUPER_MAKER')
  AND p.permission_code IN (
      'APP_VIEW', 'APP_CREATE', 'APP_EDIT', 'APP_DELETE',
      'BRANCH_VIEW', 'BRANCH_SELECT', 'APP_BRANCH_SELECT',
      'QR_VIEW', 'QR_GENERATE', 'NOTICE_VIEW'
  )
  AND NOT EXISTS (SELECT 1 FROM dbo.role_permissions WHERE role_id = r.id AND permission_id = p.id);
GO

-- 5. Assign permissions to SUPER_CHECKER
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE (r.role_name = 'SUPER_CHECKER' OR r.role_name = 'ROLE_SUPER_CHECKER')
  AND p.permission_code IN (
      'APP_VIEW', 'APP_CHECK',
      'BRANCH_VIEW', 'BRANCH_SELECT', 'APP_BRANCH_SELECT',
      'QR_VIEW', 'QR_GENERATE', 'NOTICE_VIEW'
  )
  AND NOT EXISTS (SELECT 1 FROM dbo.role_permissions WHERE role_id = r.id AND permission_id = p.id);
GO

-- 6. Ensure ADMIN, SUPER_ADMIN, CD_ADMIN, and CD_MAKER have the new permissions
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE (r.role_name IN ('ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'CD_MAKER', 'ROLE_CD_MAKER'))
  AND p.permission_code IN ('BRANCH_SELECT', 'APP_BRANCH_SELECT')
  AND NOT EXISTS (SELECT 1 FROM dbo.role_permissions WHERE role_id = r.id AND permission_id = p.id);
GO

-- 7. Seed Default Super Maker user (Default password: 123)
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE employee_id = 'supermaker')
BEGIN
    INSERT INTO dbo.users (employee_id, password, enabled, full_name, role_id, branch_id, password_change_required, failed_login_attempts)
    SELECT 'supermaker', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Central Super Maker', r.id, 
           (SELECT TOP 1 id FROM dbo.branches WHERE branch_code = '1180' OR id = 1), 0, 0
    FROM dbo.roles r
    WHERE (r.role_name = 'SUPER_MAKER' OR r.role_name = 'ROLE_SUPER_MAKER');
END
GO

-- 8. Seed Default Super Checker user (Default password: 123)
IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE employee_id = 'superchecker')
BEGIN
    INSERT INTO dbo.users (employee_id, password, enabled, full_name, role_id, branch_id, password_change_required, failed_login_attempts)
    SELECT 'superchecker', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Central Super Checker', r.id, 
           (SELECT TOP 1 id FROM dbo.branches WHERE branch_code = '1180' OR id = 1), 0, 0
    FROM dbo.roles r
    WHERE (r.role_name = 'SUPER_CHECKER' OR r.role_name = 'ROLE_SUPER_CHECKER');
END
GO
