-- ============================================================================
-- Flyway Migration V8: Granular POS Terminal & Branch Distribution Permissions
-- Replaces hardcoded role checks with granular permissions manageable in Role Management.
-- ============================================================================

-- 1. Seed granular POS Terminal & Distribution permissions
IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'POS_TERMINAL_VIEW')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('POS_TERMINAL_VIEW', 'View POS Terminals', 'POS Terminals', 'VIEW', 'View active POS terminals list, lifecycle timeline, and merchant POS summary');

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'POS_RECEIVE')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('POS_RECEIVE', 'Receive POS at Branch', 'POS Terminals', 'MANAGE', 'Access Branch POS Receive desk and confirm physical receipt of dispatched POS machines');

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'POS_ACK_UPLOAD')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('POS_ACK_UPLOAD', 'Upload Signed Acknowledgment', 'POS Terminals', 'UPLOAD', 'Upload signed merchant acknowledgment slip after POS handover');

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'POS_ACTIVATE')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('POS_ACTIVATE', 'Verify & Activate POS Terminal', 'POS Terminals', 'APPROVE', 'Verify uploaded merchant acknowledgment slip and activate POS terminal for live use');
GO

-- 2. Assign ADMIN & SUPER_ADMIN all new permissions
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE UPPER(r.role_name) IN ('ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')
  AND p.permission_code IN ('POS_TERMINAL_VIEW', 'POS_RECEIVE', 'POS_ACK_UPLOAD', 'POS_ACTIVATE')
  AND NOT EXISTS (
      SELECT 1 FROM dbo.role_permissions rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 3. Assign POS_ADMIN & CD_ADMIN granular POS terminal & inventory permissions
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE UPPER(r.role_name) IN ('POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN')
  AND p.permission_code IN ('POS_TERMINAL_VIEW', 'POS_ACTIVATE', 'TERMINAL_MANAGE', 'INVENTORY_VIEW', 'INVENTORY_MANAGE')
  AND NOT EXISTS (
      SELECT 1 FROM dbo.role_permissions rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 4. Assign BRANCH_MAKER & BRANCH_CHECKER granular Branch POS Receive & Ack Upload permissions
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE UPPER(r.role_name) IN ('BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')
  AND p.permission_code IN ('POS_TERMINAL_VIEW', 'POS_RECEIVE', 'POS_ACK_UPLOAD')
  AND NOT EXISTS (
      SELECT 1 FROM dbo.role_permissions rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 5. Assign AUDITOR view permission for POS terminals
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE UPPER(r.role_name) IN ('AUDITOR', 'ROLE_AUDITOR')
  AND p.permission_code IN ('POS_TERMINAL_VIEW')
  AND NOT EXISTS (
      SELECT 1 FROM dbo.role_permissions rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
GO
