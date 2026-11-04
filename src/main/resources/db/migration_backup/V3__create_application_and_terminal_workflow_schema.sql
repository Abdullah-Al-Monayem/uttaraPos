-- ============================================================================
-- V3: Merchant Application & Terminal Workflow Schema
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. BQR Applications Table
IF OBJECT_ID('dbo.bqr_applications', 'U') IS NULL
BEGIN
    CREATE TABLE bqr_applications (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        application_no VARCHAR(50) NOT NULL UNIQUE,
        agreement_date DATE NOT NULL,

        -- Branch & User Information
        branch_id INT NOT NULL,
        created_by INT NOT NULL,
        updated_by INT NULL,

        -- Merchant Information
        merchant_name VARCHAR(150) NOT NULL,
        owner_name VARCHAR(150) NOT NULL,
        business_type VARCHAR(100) NOT NULL,
        merchant_type VARCHAR(100) NOT NULL,
        contact_no VARCHAR(20) NOT NULL,
        email VARCHAR(100) NULL,
        company_address VARCHAR(300) NOT NULL,
        contact_address VARCHAR(300) NOT NULL,
        district_id BIGINT NULL,
        district VARCHAR(100) NOT NULL,
        postal_code VARCHAR(20) NULL,

        -- Settlement Information
        payment_method VARCHAR(50) NOT NULL DEFAULT 'Real-Time',
        settlement_account VARCHAR(30) NOT NULL,
        account_name VARCHAR(150) NOT NULL,

        -- IBFT Settlement Information (Optional for other bank accounts)
        bank_name VARCHAR(150) NULL,
        bank_branch VARCHAR(150) NULL,
        routing_no VARCHAR(20) NULL,

        -- MDR & Limit Configuration
        on_us_mdr_account DECIMAL(18,4) NOT NULL,
        on_us_mdr_credit DECIMAL(18,4) NOT NULL,
        other_mdr_account DECIMAL(18,4) NOT NULL,
        other_mdr_credit DECIMAL(18,4) NOT NULL,
        daily_limit DECIMAL(18,2) NOT NULL,
        monthly_limit DECIMAL(18,2) NOT NULL,
        fees_type VARCHAR(20) NOT NULL DEFAULT 'PERCENTAGE',

        -- Workflow Status & Remarks
        status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
        remarks VARCHAR(500) NULL,

        -- Audit Timestamps
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_at DATETIME2 NULL,

        CONSTRAINT FK_BQR_APPS_BRANCH FOREIGN KEY (branch_id) REFERENCES branches(id),
        CONSTRAINT FK_BQR_APPS_CREATED_BY FOREIGN KEY (created_by) REFERENCES users(id),
        CONSTRAINT FK_BQR_APPS_UPDATED_BY FOREIGN KEY (updated_by) REFERENCES users(id),
        CONSTRAINT FK_BQR_APPS_DISTRICT FOREIGN KEY (district_id) REFERENCES districts(id),

        CONSTRAINT CK_BQR_APPS_STATUS CHECK (
            status IN (
                'DRAFT',
                'SUBMITTED',
                'REJECTED',
                'APPROVED',
                'SENT_TO_VENDOR',
                'QR_CODE_UPLOADED',
                'QR_CODE_DOWNLOADED'
            )
        )
    );

    CREATE NONCLUSTERED INDEX IX_BQR_APPS_STATUS ON bqr_applications(status);
    CREATE NONCLUSTERED INDEX IX_BQR_APPS_BRANCH_ID ON bqr_applications(branch_id);
    CREATE NONCLUSTERED INDEX IX_BQR_APPS_SETTLEMENT_ACC ON bqr_applications(settlement_account);
    CREATE NONCLUSTERED INDEX IX_BQR_APPS_CREATED_AT ON bqr_applications(created_at DESC);
    CREATE NONCLUSTERED INDEX IX_BQR_APPS_CREATED_BY ON bqr_applications(created_by);
END;

-- 2. Application Status History Table
IF OBJECT_ID('dbo.bqr_application_status_history', 'U') IS NULL
BEGIN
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
END;

-- 3. Terminals Table (One Merchant Application -> Many Physical Terminals)
IF OBJECT_ID('dbo.terminals', 'U') IS NULL
BEGIN
    CREATE TABLE terminals (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        application_id BIGINT NOT NULL,
        terminal_name VARCHAR(150) NOT NULL,
        location VARCHAR(200) NOT NULL,
        terminal_mobile_no VARCHAR(20) NULL,
        mcc VARCHAR(10) NOT NULL,
        terminal_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_APPROVAL',
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),

        CONSTRAINT FK_TERMINALS_APPLICATION FOREIGN KEY (application_id) REFERENCES bqr_applications(id) ON DELETE CASCADE,
        CONSTRAINT CK_TERMINALS_STATUS CHECK (
            terminal_status IN (
                'PENDING_APPROVAL',
                'APPROVED',
                'SENT_TO_VENDOR',
                'QR_CODE_UPLOADED',
                'QR_CODE_DOWNLOADED'
            )
        )
    );

    CREATE NONCLUSTERED INDEX IX_TERMINALS_APPLICATION_ID ON terminals(application_id);
    CREATE NONCLUSTERED INDEX IX_TERMINALS_STATUS ON terminals(terminal_status);
END;

-- 4. QR Codes Storage & Metadata Table
IF OBJECT_ID('dbo.qr_codes', 'U') IS NULL
BEGIN
    CREATE TABLE qr_codes (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        terminal_id BIGINT NOT NULL,
        file_name VARCHAR(255) NOT NULL,
        file_path VARCHAR(500) NOT NULL,
        uploaded_by INT NOT NULL,
        uploaded_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        downloaded_by INT NULL,
        downloaded_at DATETIME2 NULL,

        CONSTRAINT FK_QR_CODES_TERMINAL FOREIGN KEY (terminal_id) REFERENCES terminals(id) ON DELETE CASCADE,
        CONSTRAINT FK_QR_CODES_UPLOADED_BY FOREIGN KEY (uploaded_by) REFERENCES users(id),
        CONSTRAINT FK_QR_CODES_DOWNLOADED_BY FOREIGN KEY (downloaded_by) REFERENCES users(id)
    );

    CREATE NONCLUSTERED INDEX IX_QR_CODES_TERMINAL_ID ON qr_codes(terminal_id);
END;

-- 5. Application Form Attachment Table
IF OBJECT_ID('dbo.application_form', 'U') IS NULL
BEGIN
    CREATE TABLE application_form (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        application_id BIGINT NOT NULL,
        file_path VARCHAR(500) NOT NULL,
        uploaded_at DATETIME2 NOT NULL DEFAULT GETDATE(),

        CONSTRAINT FK_APP_FORM_APP FOREIGN KEY (application_id) REFERENCES bqr_applications(id) ON DELETE CASCADE
    );

    CREATE NONCLUSTERED INDEX IX_APP_FORM_APP_ID ON application_form(application_id);
END;
