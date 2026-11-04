-- ============================================================================
-- V7: Clean existing duplicate terminal mobile numbers and add unique filtered index
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. Deduplicate any existing historical duplicates in dbo.terminals before creating index
WITH DuplicateTerminals AS (
    SELECT 
        id,
        terminal_mobile_no,
        ROW_NUMBER() OVER (
            PARTITION BY terminal_mobile_no 
            ORDER BY id ASC
        ) AS row_num
    FROM dbo.terminals
    WHERE terminal_mobile_no IS NOT NULL AND terminal_mobile_no <> ''
)
UPDATE DuplicateTerminals
SET terminal_mobile_no = terminal_mobile_no + '_' + CAST(id AS VARCHAR(20))
WHERE row_num > 1;

-- 2. Create the unique filtered index
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes 
    WHERE name = 'UQ_TERMINALS_MOBILE_NO' AND object_id = OBJECT_ID('dbo.terminals')
)
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX UQ_TERMINALS_MOBILE_NO 
    ON dbo.terminals(terminal_mobile_no) 
    WHERE terminal_mobile_no IS NOT NULL AND terminal_mobile_no <> '';
END;

