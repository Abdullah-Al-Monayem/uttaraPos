-- ============================================================================
-- Flyway Migration V10: Update Check Constraints for 2-Stage Maker-Checker Workflow
-- ============================================================================

-- 1. Update CK_BQR_APPS_STATUS on bqr_applications table
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_BQR_APPS_STATUS')
BEGIN
    ALTER TABLE bqr_applications DROP CONSTRAINT CK_BQR_APPS_STATUS;
END
GO

ALTER TABLE bqr_applications ADD CONSTRAINT CK_BQR_APPS_STATUS CHECK (
    status IN (
        'DRAFT',
        'SUBMITTED',
        'AUTHORIZED_BY_BRANCH',
        'REJECTED',
        'APPROVED',
        'SENT_TO_VENDOR',
        'QR_CODE_UPLOADED',
        'QR_CODE_DOWNLOADED'
    )
);
GO

-- 2. Update CK_TERMINALS_STATUS on terminals table
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_TERMINALS_STATUS')
BEGIN
    ALTER TABLE terminals DROP CONSTRAINT CK_TERMINALS_STATUS;
END
GO

ALTER TABLE terminals ADD CONSTRAINT CK_TERMINALS_STATUS CHECK (
    terminal_status IN (
        'PENDING_APPROVAL',
        'AUTHORIZED_BY_BRANCH',
        'APPROVED',
        'SENT_TO_VENDOR',
        'QR_CODE_UPLOADED',
        'QR_CODE_DOWNLOADED'
    )
);
GO
