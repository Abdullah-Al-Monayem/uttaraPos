-- ============================================================================
-- V1: Comprehensive POS Management System Schema
-- Database: Microsoft SQL Server
-- Project: Uttara Bank PLC - POS Management System
-- ============================================================================

SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;

-- 1. Branches Table
IF OBJECT_ID('dbo.branches', 'U') IS NULL
BEGIN
    CREATE TABLE branches (
        id INT IDENTITY(1,1) PRIMARY KEY,
        branch_code VARCHAR(20) NOT NULL UNIQUE,
        branch_name VARCHAR(150) NOT NULL,
        address VARCHAR(500) NULL,
        status BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_BRANCHES_CODE ON branches(branch_code);
    CREATE NONCLUSTERED INDEX IX_BRANCHES_STATUS ON branches(status);
END;

-- 2. Roles Table
IF OBJECT_ID('dbo.roles', 'U') IS NULL
BEGIN
    CREATE TABLE roles (
        id INT IDENTITY(1,1) PRIMARY KEY,
        role_name VARCHAR(100) NOT NULL UNIQUE,
        description VARCHAR(255) NULL,
        status BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_ROLES_NAME ON roles(role_name);
END;

-- 3. Permissions Table
IF OBJECT_ID('dbo.permissions', 'U') IS NULL
BEGIN
    CREATE TABLE permissions (
        id INT IDENTITY(1,1) PRIMARY KEY,
        permission_code VARCHAR(100) NOT NULL UNIQUE,
        permission_name VARCHAR(150) NOT NULL,
        module_name VARCHAR(100) NOT NULL,
        action_type VARCHAR(50) NOT NULL,
        description VARCHAR(255) NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_PERMISSIONS_CODE ON permissions(permission_code);
    CREATE NONCLUSTERED INDEX IX_PERMISSIONS_MODULE ON permissions(module_name);
END;

-- 4. Role Permissions Mapping Table
IF OBJECT_ID('dbo.role_permissions', 'U') IS NULL
BEGIN
    CREATE TABLE role_permissions (
        role_id INT NOT NULL,
        permission_id INT NOT NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        PRIMARY KEY (role_id, permission_id),
        CONSTRAINT FK_ROLE_PERM_ROLE FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
        CONSTRAINT FK_ROLE_PERM_PERM FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
    );

    CREATE NONCLUSTERED INDEX IX_ROLE_PERMISSIONS_ROLE_ID ON role_permissions(role_id);
    CREATE NONCLUSTERED INDEX IX_ROLE_PERMISSIONS_PERM_ID ON role_permissions(permission_id);
END;

-- 5. Users Table
IF OBJECT_ID('dbo.users', 'U') IS NULL
BEGIN
    CREATE TABLE users (
        id INT IDENTITY(1,1) PRIMARY KEY,
        employee_id VARCHAR(100) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        enabled BIT NOT NULL DEFAULT 1,
        full_name VARCHAR(150) NOT NULL,
        role_id INT NOT NULL,
        branch_id INT NULL,
        password_change_required BIT NOT NULL DEFAULT 0,
        failed_login_attempts INT NOT NULL DEFAULT 0,
        account_locked_until DATETIME2 NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        CONSTRAINT FK_USERS_ROLE FOREIGN KEY (role_id) REFERENCES roles(id),
        CONSTRAINT FK_USERS_BRANCH FOREIGN KEY (branch_id) REFERENCES branches(id)
    );

    CREATE NONCLUSTERED INDEX IX_USERS_EMPLOYEE_ID ON users(employee_id);
    CREATE NONCLUSTERED INDEX IX_USERS_ROLE_ID ON users(role_id);
    CREATE NONCLUSTERED INDEX IX_USERS_BRANCH_ID ON users(branch_id);
    CREATE NONCLUSTERED INDEX IX_USERS_ENABLED ON users(enabled);
END;

-- 6. Divisions Table
IF OBJECT_ID('dbo.divisions', 'U') IS NULL
BEGIN
    CREATE TABLE divisions (
        id BIGINT PRIMARY KEY,
        division_name VARCHAR(100) NOT NULL,
        division_code VARCHAR(20) NOT NULL
    );
END;

-- 7. Districts Table
IF OBJECT_ID('dbo.districts', 'U') IS NULL
BEGIN
    CREATE TABLE districts (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        district_name VARCHAR(100) NOT NULL,
        district_code VARCHAR(20) NOT NULL,
        division_id BIGINT NOT NULL,
        CONSTRAINT FK_DISTRICTS_DIVISION FOREIGN KEY (division_id) REFERENCES divisions(id)
    );

    CREATE NONCLUSTERED INDEX IX_DISTRICTS_DIVISION_ID ON districts(division_id);
    CREATE NONCLUSTERED INDEX IX_DISTRICTS_NAME ON districts(district_name);
END;

-- 8. Business Types Lookup Table
IF OBJECT_ID('dbo.business_types', 'U') IS NULL
BEGIN
    CREATE TABLE business_types (
        id BIGINT PRIMARY KEY,
        description VARCHAR(255) NOT NULL,
        status BIT NOT NULL DEFAULT 1
    );
END;

-- 9. Terminal Types Lookup Table
IF OBJECT_ID('dbo.terminal_types', 'U') IS NULL
BEGIN
    CREATE TABLE terminal_types (
        id BIGINT PRIMARY KEY,
        merchant_type VARCHAR(255) NOT NULL,
        status BIT NOT NULL DEFAULT 1
    );
END;

-- 10. Payment Modes Lookup Table
IF OBJECT_ID('dbo.t_payment_modes', 'U') IS NULL
BEGIN
    CREATE TABLE t_payment_modes (
        id BIGINT PRIMARY KEY,
        payment_mode VARCHAR(255) NOT NULL,
        status BIT NOT NULL DEFAULT 1
    );
END;

-- 11. MCC Codes Reference Table
IF OBJECT_ID('dbo.mcc_codes', 'U') IS NULL
BEGIN
    CREATE TABLE mcc_codes (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        code VARCHAR(4) NOT NULL UNIQUE,
        category_name VARCHAR(200) NOT NULL,
        status BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_MCC_CODES_CODE ON mcc_codes(code);
    CREATE NONCLUSTERED INDEX IX_MCC_CODES_STATUS ON mcc_codes(status);
END;

-- 12. Merchant Applications Table
IF OBJECT_ID('dbo.bqr_applications', 'U') IS NULL
BEGIN
    CREATE TABLE bqr_applications (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        application_no VARCHAR(50) NOT NULL UNIQUE,
        agreement_date DATE NOT NULL,

        -- Branch & Audit Ownership
        branch_id INT NOT NULL,
        created_by INT NOT NULL,
        updated_by INT NULL,

        -- Merchant Profile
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
        payment_method VARCHAR(50) NOT NULL DEFAULT 'BEFTN',
        settlement_account VARCHAR(30) NOT NULL,
        account_name VARCHAR(150) NOT NULL,

        -- External Bank Account Details (Optional)
        bank_name VARCHAR(150) NULL,
        bank_branch VARCHAR(150) NULL,
        routing_no VARCHAR(20) NULL,

        -- MDR & Limit Configuration
        on_us_mdr_account DECIMAL(18,4) NOT NULL DEFAULT 0.5,
        on_us_mdr_credit DECIMAL(18,4) NOT NULL DEFAULT 0.5,
        other_mdr_account DECIMAL(18,4) NOT NULL DEFAULT 1.0,
        other_mdr_credit DECIMAL(18,4) NOT NULL DEFAULT 1.0,
        daily_limit DECIMAL(18,2) NOT NULL DEFAULT 500000.00,
        monthly_limit DECIMAL(18,2) NOT NULL DEFAULT 5000000.00,
        fees_type VARCHAR(20) NOT NULL DEFAULT 'PERCENTAGE',

        -- Workflow Status & Remarks
        status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
        remarks VARCHAR(500) NULL,
        rejection_reason NVARCHAR(500) NULL,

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
                'AUTHORIZED_BY_BRANCH',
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

-- 13. Application Status History Table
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

-- 14. Terminals / POS Outlets Table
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
        rejection_reason NVARCHAR(500) NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),

        CONSTRAINT FK_TERMINALS_APPLICATION FOREIGN KEY (application_id) REFERENCES bqr_applications(id) ON DELETE CASCADE,
        CONSTRAINT CK_TERMINALS_STATUS CHECK (
            terminal_status IN (
                'PENDING_APPROVAL',
                'AUTHORIZED_BY_BRANCH',
                'APPROVED',
                'SENT_TO_VENDOR',
                'QR_CODE_UPLOADED',
                'QR_CODE_DOWNLOADED',
                'REJECTED'
            )
        )
    );

    CREATE NONCLUSTERED INDEX IX_TERMINALS_APPLICATION_ID ON terminals(application_id);
    CREATE NONCLUSTERED INDEX IX_TERMINALS_STATUS ON terminals(terminal_status);
    CREATE UNIQUE NONCLUSTERED INDEX UQ_TERMINALS_SETTLEMENT_MOBILE 
        ON terminals (terminal_mobile_no, application_id) 
        WHERE terminal_mobile_no IS NOT NULL;
END;

-- 15. POS Machines Inventory Table
IF OBJECT_ID('dbo.pos_machines', 'U') IS NULL
BEGIN
    CREATE TABLE pos_machines (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        serial_number VARCHAR(100) NOT NULL UNIQUE,
        model_name VARCHAR(100) NOT NULL,
        brand VARCHAR(100) NULL,
        pos_type VARCHAR(50) NOT NULL DEFAULT 'ANDROID_POS', -- ANDROID_POS, DESKTOP_POS, MOBILE_POS
        status VARCHAR(30) NOT NULL DEFAULT 'IN_STOCK',       -- IN_STOCK, ALLOCATED, FAULTY, UNDER_MAINTENANCE, RETIRED
        allocated_terminal_id BIGINT NULL,
        remarks NVARCHAR(500) NULL,
        created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_by VARCHAR(50) NULL,
        updated_at DATETIME2 NULL,
        CONSTRAINT FK_pos_machine_terminal FOREIGN KEY (allocated_terminal_id) REFERENCES terminals(id)
    );

    CREATE NONCLUSTERED INDEX IX_pos_machines_status ON pos_machines(status);
    CREATE NONCLUSTERED INDEX IX_pos_machines_serial ON pos_machines(serial_number);
    CREATE NONCLUSTERED INDEX IX_pos_machines_allocated_term ON pos_machines(allocated_terminal_id);
END;

-- 16. SIM Cards Inventory Table
IF OBJECT_ID('dbo.sim_cards', 'U') IS NULL
BEGIN
    CREATE TABLE sim_cards (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        mobile_number VARCHAR(20) NOT NULL UNIQUE,
        iccid VARCHAR(30) NOT NULL UNIQUE,
        operator VARCHAR(50) NOT NULL,                  -- GRAMEENPHONE, ROBI, BANGLALINK, TELETALK
        status VARCHAR(30) NOT NULL DEFAULT 'IN_STOCK', -- IN_STOCK, ALLOCATED, SUSPENDED, DEACTIVATED
        allocated_pos_machine_id BIGINT NULL,
        remarks NVARCHAR(500) NULL,
        created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_by VARCHAR(50) NULL,
        updated_at DATETIME2 NULL,
        CONSTRAINT FK_sim_card_pos_machine FOREIGN KEY (allocated_pos_machine_id) REFERENCES pos_machines(id)
    );

    CREATE NONCLUSTERED INDEX IX_sim_cards_status ON sim_cards(status);
    CREATE NONCLUSTERED INDEX IX_sim_cards_mobile ON sim_cards(mobile_number);
    CREATE NONCLUSTERED INDEX IX_sim_cards_allocated_pos ON sim_cards(allocated_pos_machine_id);
END;

-- 17. Roll Paper Requisitions Table
IF OBJECT_ID('dbo.roll_paper_requisitions', 'U') IS NULL
BEGIN
    CREATE TABLE roll_paper_requisitions (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        requisition_no VARCHAR(50) NOT NULL UNIQUE,
        branch_id INT NOT NULL,
        application_id BIGINT NULL,
        terminal_id BIGINT NULL,
        merchant_name NVARCHAR(200) NOT NULL,
        item_type VARCHAR(50) NOT NULL DEFAULT 'ROLL_PAPER_57MM', -- ROLL_PAPER_57MM, ROLL_PAPER_80MM
        quantity_requested INT NOT NULL,
        quantity_approved INT NULL,
        status VARCHAR(30) NOT NULL DEFAULT 'PENDING',            -- PENDING, APPROVED, DISPATCHED, DELIVERED, REJECTED
        maker_user_id INT NOT NULL,
        maker_remarks NVARCHAR(500) NULL,
        checker_user_id INT NULL,
        checker_remarks NVARCHAR(500) NULL,
        checker_action_at DATETIME2 NULL,
        pos_admin_user_id INT NULL,
        pos_admin_remarks NVARCHAR(500) NULL,
        pos_admin_action_at DATETIME2 NULL,
        dispatched_at DATETIME2 NULL,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_at DATETIME2 NULL,
        CONSTRAINT FK_requisition_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
        CONSTRAINT FK_requisition_application FOREIGN KEY (application_id) REFERENCES bqr_applications(id),
        CONSTRAINT FK_requisition_terminal FOREIGN KEY (terminal_id) REFERENCES terminals(id),
        CONSTRAINT FK_requisition_maker FOREIGN KEY (maker_user_id) REFERENCES users(id),
        CONSTRAINT FK_requisition_checker FOREIGN KEY (checker_user_id) REFERENCES users(id),
        CONSTRAINT FK_requisition_pos_admin FOREIGN KEY (pos_admin_user_id) REFERENCES users(id)
    );

    CREATE NONCLUSTERED INDEX IX_requisition_status ON roll_paper_requisitions(status);
    CREATE NONCLUSTERED INDEX IX_requisition_branch ON roll_paper_requisitions(branch_id);
    CREATE NONCLUSTERED INDEX IX_requisition_created ON roll_paper_requisitions(created_at DESC);
END;

-- 18. Application Form Document Storage Table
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

-- 19. Vendor Export Batches Table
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
        status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED',
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_FILE_ID ON itcl_export_batches(file_id);
    CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_CREATED_AT ON itcl_export_batches(created_at DESC);
END;

-- 20. Vendor Export Batch Items Junction Table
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

-- 21. Report Dispatch Log Table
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

-- 22. Dynamic System Configurations Table
IF OBJECT_ID('dbo.system_configurations', 'U') IS NULL
BEGIN
    CREATE TABLE system_configurations (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        config_key VARCHAR(100) NOT NULL UNIQUE,
        display_name VARCHAR(150) NOT NULL,
        config_value NVARCHAR(MAX) NULL,
        config_type VARCHAR(30) NOT NULL DEFAULT 'BOOLEAN',
        category VARCHAR(50) NOT NULL DEFAULT 'FEATURE_FLAG',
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

-- 23. Broadcast Notices & Circulars Table
IF OBJECT_ID('dbo.notices', 'U') IS NULL
BEGIN
    CREATE TABLE notices (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(255) NOT NULL,
        content NVARCHAR(MAX) NOT NULL,
        priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
        category VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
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

-- 24. Audit Trail & Activity Logs Table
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

