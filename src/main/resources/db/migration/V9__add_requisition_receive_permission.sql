-- ============================================================================
-- Flyway Migration V9: Granular Roll Paper Branch Receive Permission
-- ============================================================================

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'REQUISITION_RECEIVE')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('REQUISITION_RECEIVE', 'Receive Roll Paper at Branch', 'Roll Paper Requisitions', 'MANAGE', 'Confirm branch receipt of dispatched roll paper requisitions');
GO

INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r
CROSS JOIN dbo.permissions p
WHERE UPPER(r.role_name) IN ('ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')
  AND p.permission_code = 'REQUISITION_RECEIVE'
  AND NOT EXISTS (
      SELECT 1 FROM dbo.role_permissions rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
GO
