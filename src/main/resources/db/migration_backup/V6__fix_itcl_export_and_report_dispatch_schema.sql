-- ============================================================================
-- V6: Fix Application Status History, QR Codes, Export Batches & Report Dispatch Schema
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. Drop and recreate bqr_application_status_history table
IF OBJECT_ID('dbo.bqr_application_status_history', 'U') IS NOT NULL
    DROP TABLE dbo.bqr_application_status_history;

CREATE TABLE bqr_application_status_history (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    application_id BIGINT NOT NULL,
    from_status VARCHAR(30) NULL,
    to_status VARCHAR(30) NOT NULL,
    action VARCHAR(100) NOT NULL DEFAULT 'STATUS_CHANGE',
    remarks VARCHAR(500) NULL,
    changed_by INT NOT NULL,
    changed_at DATETIME2 NOT NULL DEFAULT GETDATE(),

    CONSTRAINT FK_STATUS_HIST_APP FOREIGN KEY (application_id) REFERENCES bqr_applications(id) ON DELETE CASCADE,
    CONSTRAINT FK_STATUS_HIST_USER FOREIGN KEY (changed_by) REFERENCES users(id)
);

CREATE NONCLUSTERED INDEX IX_STATUS_HIST_APP_ID ON bqr_application_status_history(application_id);
CREATE NONCLUSTERED INDEX IX_STATUS_HIST_TO_STATUS ON bqr_application_status_history(to_status);
CREATE NONCLUSTERED INDEX IX_STATUS_HIST_CHANGED_AT ON bqr_application_status_history(changed_at DESC);

-- 2. Drop and recreate itcl_export_batches and junction table
IF OBJECT_ID('dbo.itcl_export_batch_items', 'U') IS NOT NULL
    DROP TABLE dbo.itcl_export_batch_items;

IF OBJECT_ID('dbo.itcl_export_batches', 'U') IS NOT NULL
    DROP TABLE dbo.itcl_export_batches;

CREATE TABLE itcl_export_batches (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    export_date DATE NOT NULL,
    sequence_no INT NOT NULL,
    file_id VARCHAR(50) NOT NULL UNIQUE,
    total_applications INT NOT NULL DEFAULT 0,
    total_terminals INT NOT NULL DEFAULT 0,
    created_by VARCHAR(100) NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PROCESSING',
    created_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_FILE_ID ON itcl_export_batches(file_id);
CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_DATE_SEQ ON itcl_export_batches(export_date, sequence_no);
CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_CREATED_AT ON itcl_export_batches(created_at DESC);

CREATE TABLE itcl_export_batch_items (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    application_id BIGINT NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),

    CONSTRAINT FK_BATCH_ITEMS_BATCH FOREIGN KEY (batch_id) REFERENCES itcl_export_batches(id) ON DELETE CASCADE,
    CONSTRAINT FK_BATCH_ITEMS_APPLICATION FOREIGN KEY (application_id) REFERENCES bqr_applications(id)
);

CREATE NONCLUSTERED INDEX IX_BATCH_ITEMS_BATCH_ID ON itcl_export_batch_items(batch_id);
CREATE NONCLUSTERED INDEX IX_BATCH_ITEMS_APP_ID ON itcl_export_batch_items(application_id);

-- 3. Drop and recreate report_dispatch_log table
IF OBJECT_ID('dbo.report_dispatch_logs', 'U') IS NOT NULL
    DROP TABLE dbo.report_dispatch_logs;

IF OBJECT_ID('dbo.report_dispatch_log', 'U') IS NOT NULL
    DROP TABLE dbo.report_dispatch_log;

CREATE TABLE report_dispatch_log (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    dispatch_year INT NOT NULL,
    sequence_no INT NOT NULL,
    dispatch_no VARCHAR(50) NOT NULL,
    report_type VARCHAR(50) NOT NULL,
    generated_by INT NULL,
    generated_at DATETIME2 NOT NULL DEFAULT GETDATE(),

    CONSTRAINT FK_REPORT_DISPATCH_USER FOREIGN KEY (generated_by) REFERENCES users(id)
);

CREATE NONCLUSTERED INDEX IX_REPORT_DISPATCH_YEAR_SEQ ON report_dispatch_log(dispatch_year, sequence_no);
CREATE NONCLUSTERED INDEX IX_REPORT_DISPATCH_NO ON report_dispatch_log(dispatch_no);
