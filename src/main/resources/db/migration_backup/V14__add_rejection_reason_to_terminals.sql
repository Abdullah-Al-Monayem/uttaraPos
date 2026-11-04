-- ============================================================================
-- Flyway Migration V14: Add rejection_reason to terminals and update status constraint
-- ============================================================================

IF OBJECT_ID('dbo.bqr_terminals', 'U') IS NOT NULL
   AND NOT EXISTS (
       SELECT 1 FROM sys.columns 
       WHERE object_id = OBJECT_ID('dbo.bqr_terminals') 
         AND name = 'rejection_reason'
   )
BEGIN
    ALTER TABLE dbo.bqr_terminals ADD rejection_reason VARCHAR(500) NULL;
END
GO

IF OBJECT_ID('dbo.terminals', 'U') IS NOT NULL
   AND NOT EXISTS (
       SELECT 1 FROM sys.columns 
       WHERE object_id = OBJECT_ID('dbo.terminals') 
         AND name = 'rejection_reason'
   )
BEGIN
    ALTER TABLE dbo.terminals ADD rejection_reason VARCHAR(500) NULL;
END
GO

IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_TERMINALS_STATUS')
BEGIN
    ALTER TABLE terminals DROP CONSTRAINT CK_TERMINALS_STATUS;
END
GO

IF OBJECT_ID('dbo.terminals', 'U') IS NOT NULL
BEGIN
    ALTER TABLE terminals ADD CONSTRAINT CK_TERMINALS_STATUS CHECK (
        terminal_status IN (
            'PENDING_APPROVAL',
            'AUTHORIZED_BY_BRANCH',
            'APPROVED',
            'SENT_TO_VENDOR',
            'QR_CODE_UPLOADED',
            'QR_CODE_DOWNLOADED',
            'REJECTED'
        )
    );
END
GO
