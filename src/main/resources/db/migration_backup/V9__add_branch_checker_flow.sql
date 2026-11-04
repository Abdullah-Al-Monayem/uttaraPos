-- ============================================================================
-- Flyway Migration V9: 2-Stage Maker-Checker Workflow & Branch Checker Role Permissions
-- ============================================================================

-- 1. Ensure BRANCH_CHECKER role exists in roles table
IF NOT EXISTS (SELECT 1 FROM roles WHERE role_name = 'BRANCH_CHECKER' OR role_name = 'ROLE_BRANCH_CHECKER')
BEGIN
    INSERT INTO roles (role_name, description, status)
    VALUES ('BRANCH_CHECKER', 'Branch Checker (Manager / Second Officer)', 1);
END
GO

-- 2. Ensure APP_CHECK Permission exists in permissions table
IF NOT EXISTS (SELECT 1 FROM permissions WHERE permission_code = 'APP_CHECK')
BEGIN
    INSERT INTO permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('APP_CHECK', 'Check & Verify Application', 'Merchant Applications', 'CHECK', 'Branch Checker verification, recommending, or returning applications');
END
GO

-- 3. Ensure APP_APPROVE Permission exists in permissions table
IF NOT EXISTS (SELECT 1 FROM permissions WHERE permission_code = 'APP_APPROVE')
BEGIN
    INSERT INTO permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('APP_APPROVE', 'Final Approve Application', 'Merchant Applications', 'APPROVE', 'CD Admin final approval, terminal assignment, and rejection');
END
GO

-- 3. Assign Default Permissions to BRANCH_CHECKER role
-- Permissions: APP_VIEW, APP_CHECK, APP_REJECT, QR_VIEW, QR_DOWNLOAD, NOTICE_VIEW
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name = 'BRANCH_CHECKER' OR r.role_name = 'ROLE_BRANCH_CHECKER')
  AND p.permission_code IN ('APP_VIEW', 'APP_CHECK', 'QR_VIEW', 'QR_DOWNLOAD', 'QR_GENERATE', 'NOTICE_VIEW')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);
GO

-- 4. Ensure ADMIN and CD_ADMIN roles have both APP_CHECK and APP_APPROVE permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name IN ('ADMIN', 'ROLE_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN'))
  AND p.permission_code IN ('APP_CHECK', 'APP_APPROVE')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);
GO

-- 5. Seed Default Branch Checker user if not already present (Default password: 123)
IF NOT EXISTS (SELECT 1 FROM users WHERE employee_id = 'checker')
BEGIN
    INSERT INTO users (employee_id, password, enabled, full_name, role_id, branch_id, password_change_required, failed_login_attempts)
    SELECT 'checker', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Branch Checker (Manager)', r.id, 2, 0, 0
    FROM roles r
    WHERE (r.role_name = 'BRANCH_CHECKER' OR r.role_name = 'ROLE_BRANCH_CHECKER');
END
GO
