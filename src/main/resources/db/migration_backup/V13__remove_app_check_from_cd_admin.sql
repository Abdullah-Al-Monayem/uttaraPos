-- ============================================================================
-- V13: Revoke APP_CHECK permission from CD_ADMIN roles
-- Authorize is exclusively for Branch Checker (Stage 1).
-- Card Division performs Final Approval (Stage 2) via APP_APPROVE.
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

IF OBJECT_ID('dbo.role_permissions', 'U') IS NOT NULL 
   AND OBJECT_ID('dbo.roles', 'U') IS NOT NULL 
   AND OBJECT_ID('dbo.permissions', 'U') IS NOT NULL
BEGIN
    DELETE rp
    FROM dbo.role_permissions rp
    INNER JOIN dbo.roles r ON rp.role_id = r.id
    INNER JOIN dbo.permissions p ON rp.permission_id = p.id
    WHERE (UPPER(r.role_name) LIKE '%CD_ADMIN%' OR UPPER(r.role_name) LIKE '%CD ADMIN%')
      AND p.permission_code = 'APP_CHECK';
END;
