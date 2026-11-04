-- ============================================================================
-- V11: Scope terminal mobile uniqueness to application/settlement account
-- Drop global uniqueness on terminal_mobile_no and add index on (application_id, terminal_mobile_no)
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. Drop existing global unique index on terminal_mobile_no if present
IF EXISTS (
    SELECT 1 FROM sys.indexes 
    WHERE name = 'UQ_TERMINALS_MOBILE_NO' AND object_id = OBJECT_ID('dbo.terminals')
)
BEGIN
    DROP INDEX UQ_TERMINALS_MOBILE_NO ON dbo.terminals;
END;

-- 2. Deduplicate any intra-application duplicate terminal mobile numbers before index creation
WITH DuplicateAppTerminals AS (
    SELECT 
        id,
        terminal_mobile_no,
        ROW_NUMBER() OVER (
            PARTITION BY application_id, terminal_mobile_no 
            ORDER BY id ASC
        ) AS row_num
    FROM dbo.terminals
    WHERE terminal_mobile_no IS NOT NULL AND terminal_mobile_no <> ''
)
UPDATE DuplicateAppTerminals
SET terminal_mobile_no = terminal_mobile_no + '_' + CAST(id AS VARCHAR(20))
WHERE row_num > 1;

-- 3. Create unique filtered index scoped to (application_id, terminal_mobile_no)
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes 
    WHERE name = 'UQ_TERMINALS_APP_MOBILE' AND object_id = OBJECT_ID('dbo.terminals')
)
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX UQ_TERMINALS_APP_MOBILE 
    ON dbo.terminals(application_id, terminal_mobile_no) 
    WHERE terminal_mobile_no IS NOT NULL AND terminal_mobile_no <> '';
END;
