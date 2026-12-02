-- ============================================================================
-- Flyway Migration V7: Add POS Terminal Hardware Distribution Lifecycle
-- Flow: Dispatched (HO) -> Received at Branch (Maker) -> Acknowledgment Uploaded -> Verified & Activated (HO)
-- ============================================================================

-- 1. Add tracking columns to terminals table
IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'terminals' AND COLUMN_NAME = 'dispatched_at')
BEGIN
    ALTER TABLE terminals ADD
        dispatched_at DATETIME2 NULL,
        dispatched_by VARCHAR(100) NULL,
        branch_received_at DATETIME2 NULL,
        branch_received_by VARCHAR(100) NULL,
        acknowledgment_file_path VARCHAR(500) NULL,
        acknowledgment_uploaded_at DATETIME2 NULL,
        acknowledgment_uploaded_by VARCHAR(100) NULL,
        activated_at DATETIME2 NULL,
        activated_by VARCHAR(100) NULL;
END
GO

-- 2. Update Check Constraint on terminals table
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
        'DISPATCHED',
        'RECEIVED_BY_BRANCH',
        'ACKNOWLEDGMENT_UPLOADED',
        'QR_CODE_UPLOADED',
        'QR_CODE_DOWNLOADED',
        'REJECTED'
    )
);
GO

-- 3. Update Check Constraint on bqr_applications table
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
        'DISPATCHED',
        'RECEIVED_BY_BRANCH',
        'ACKNOWLEDGMENT_UPLOADED',
        'QR_CODE_UPLOADED',
        'QR_CODE_DOWNLOADED'
    )
);
GO
