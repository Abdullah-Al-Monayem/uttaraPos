-- ============================================================================
-- V4: Operations, ITCL Export, Reports, System Configuration & Notices Schema
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. ITCL Export Batches Table
IF OBJECT_ID('dbo.itcl_export_batches', 'U') IS NULL
BEGIN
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
END;

-- 2. ITCL Export Batch Items Junction Table
IF OBJECT_ID('dbo.itcl_export_batch_items', 'U') IS NULL
BEGIN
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
END;

-- 3. Report Dispatch Log Table
IF OBJECT_ID('dbo.report_dispatch_log', 'U') IS NULL
BEGIN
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
END;

-- 4. Dynamic System Configurations Table
IF OBJECT_ID('dbo.system_configurations', 'U') IS NULL
BEGIN
    CREATE TABLE system_configurations (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        config_key VARCHAR(100) NOT NULL UNIQUE,
        display_name VARCHAR(150) NOT NULL,
        config_value NVARCHAR(MAX) NULL,
        config_type VARCHAR(30) NOT NULL DEFAULT 'BOOLEAN', -- BOOLEAN, STRING, NUMBER, JSON
        category VARCHAR(50) NOT NULL DEFAULT 'FEATURE_FLAG', -- FEATURE_FLAG, SECURITY, APPLICATION, NOTIFICATION, SYSTEM
        description VARCHAR(500) NULL,
        is_enabled BIT NOT NULL DEFAULT 1,
        is_editable BIT NOT NULL DEFAULT 1,
        updated_by VARCHAR(100) NULL,
        updated_at DATETIME2 NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_SYS_CONFIG_CATEGORY ON system_configurations(category);
    CREATE NONCLUSTERED INDEX IX_SYS_CONFIG_KEY ON system_configurations(config_key);
END;

-- 5. Broadcast Notices & Circulars Table
IF OBJECT_ID('dbo.notices', 'U') IS NULL
BEGIN
    CREATE TABLE notices (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(255) NOT NULL,
        content NVARCHAR(MAX) NOT NULL,
        priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL', -- NORMAL, IMPORTANT, URGENT
        category VARCHAR(50) NOT NULL DEFAULT 'GENERAL', -- GENERAL, INSTRUCTION, CIRCULAR, TECHNICAL, MAINTENANCE
        pdf_file_name NVARCHAR(255) NULL,
        pdf_file_path NVARCHAR(500) NULL,
        pdf_file_size BIGINT NULL,
        is_active BIT NOT NULL DEFAULT 1,
        is_pinned BIT NOT NULL DEFAULT 0,
        published_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        created_by_user_id INT NOT NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_at DATETIME2 NULL,

        CONSTRAINT FK_NOTICES_USER FOREIGN KEY (created_by_user_id) REFERENCES users(id)
    );

    CREATE NONCLUSTERED INDEX IX_NOTICES_ACTIVE_PINNED ON notices(is_active, is_pinned, published_at DESC);
    CREATE NONCLUSTERED INDEX IX_NOTICES_CREATED_BY ON notices(created_by_user_id);
END;

-- 6. Audit Trail & Activity Logs Table
IF OBJECT_ID('dbo.audit_logs', 'U') IS NULL
BEGIN
    CREATE TABLE audit_logs (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        username VARCHAR(100) NOT NULL,
        action VARCHAR(100) NOT NULL,
        entity_name VARCHAR(100) NULL,
        entity_id VARCHAR(50) NULL,
        details VARCHAR(1000) NULL,
        ip_address VARCHAR(50) NULL,
        [timestamp] DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_AUDIT_LOGS_ENTITY ON audit_logs(entity_name, entity_id);
    CREATE NONCLUSTERED INDEX IX_AUDIT_LOGS_USERNAME ON audit_logs(username);
    CREATE NONCLUSTERED INDEX IX_AUDIT_LOGS_TIMESTAMP ON audit_logs([timestamp] DESC);
END;
