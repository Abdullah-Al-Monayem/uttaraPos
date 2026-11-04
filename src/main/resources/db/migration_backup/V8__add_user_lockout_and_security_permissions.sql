-- ============================================================================
-- V8: Add User Lockout Fields, Security Permissions, and Dynamic Security Configs
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. Add Lockout Columns to Users table
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'[users]') AND name = 'failed_login_attempts')
BEGIN
    ALTER TABLE [users] ADD [failed_login_attempts] INT NOT NULL CONSTRAINT DF_users_failed_login DEFAULT 0;
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'[users]') AND name = 'account_locked_until')
BEGIN
    ALTER TABLE [users] ADD [account_locked_until] DATETIME2 NULL;
END
GO

-- 2. Seed Granular Permissions for Unlocking Users and Managing Security
IF NOT EXISTS (SELECT 1 FROM permissions WHERE permission_code = 'USER_UNLOCK')
BEGIN
    INSERT INTO permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('USER_UNLOCK', 'Unlock User Account', 'User Management', 'EDIT', 'Manually unlock user accounts locked due to repeated failed login attempts');
END
GO

IF NOT EXISTS (SELECT 1 FROM permissions WHERE permission_code = 'SECURITY_MANAGE')
BEGIN
    INSERT INTO permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('SECURITY_MANAGE', 'Manage Security & Rate Limits', 'System Security', 'MANAGE', 'Manage brute force lockout policy, IP rate limits, and unblock throttled client IPs');
END
GO

-- Assign USER_UNLOCK and SECURITY_MANAGE to ADMIN & ROLE_ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name = 'ADMIN' OR r.role_name = 'ROLE_ADMIN' OR r.role_name = 'SUPER_ADMIN' OR r.role_name = 'ROLE_SUPER_ADMIN')
  AND p.permission_code IN ('USER_UNLOCK', 'SECURITY_MANAGE')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);
GO

-- Assign USER_UNLOCK to CD_ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name = 'CD_ADMIN' OR r.role_name = 'ROLE_CD_ADMIN')
  AND p.permission_code = 'USER_UNLOCK'
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);
GO

-- 3. Seed Security System Configurations (if not already existing)
IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'SECURITY_LOCKOUT_DURATION_MINUTES')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('SECURITY_LOCKOUT_DURATION_MINUTES', 'Account Lockout Duration (Minutes)', '5', 'NUMBER', 'SECURITY', 'Duration in minutes an account remains locked after reaching max failed login attempts', 1, 1, 'SYSTEM', GETDATE());
END
GO

IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'SECURITY_RATE_LIMIT_ENABLED')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('SECURITY_RATE_LIMIT_ENABLED', 'IP Rate Limiting for Login', 'true', 'BOOLEAN', 'SECURITY', 'Enable or disable IP-level request rate limiting on the login endpoint', 1, 1, 'SYSTEM', GETDATE());
END
GO

IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'SECURITY_RATE_LIMIT_MAX_PER_MINUTE')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('SECURITY_RATE_LIMIT_MAX_PER_MINUTE', 'Max Login Requests Per Minute Per IP', '10', 'NUMBER', 'SECURITY', 'Maximum allowed login requests per minute from a single IP address before temporary block', 1, 1, 'SYSTEM', GETDATE());
END
GO

IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'SECURITY_PROGRESSIVE_DELAY_ENABLED')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('SECURITY_PROGRESSIVE_DELAY_ENABLED', 'Progressive Delay on Failed Attempts', 'true', 'BOOLEAN', 'SECURITY', 'Introduce artificial progressive delays (1-3s) after consecutive failed logins to defeat automated bots', 1, 1, 'SYSTEM', GETDATE());
END
GO
