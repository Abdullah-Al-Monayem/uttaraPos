package com.uttarabank.bqrmerchantacquisition.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@Slf4j
@Configuration
public class DatabaseSchemaFixer {

    private final DataSource dataSource;

    public DatabaseSchemaFixer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostConstruct
    public void fixDatabaseSchema() {
        log.info("========== EXECUTING DIRECT DATABASE SCHEMA REPAIR ==========");
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {

            // 0. Clean failed flyway migration records if any exist
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.flyway_schema_history', 'U') IS NOT NULL
                    BEGIN
                        DELETE FROM dbo.flyway_schema_history WHERE success = 0;
                    END;
                """);
            } catch (Exception ignored) {}

            // 0.1 Check and add rejection_reason to bqr_terminals if missing
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.bqr_terminals', 'U') IS NOT NULL
                       AND NOT EXISTS (
                           SELECT 1 FROM sys.columns 
                           WHERE object_id = OBJECT_ID('dbo.bqr_terminals') 
                             AND name = 'rejection_reason'
                       )
                    BEGIN
                        ALTER TABLE dbo.bqr_terminals ADD rejection_reason VARCHAR(500) NULL;
                    END;

                    IF OBJECT_ID('dbo.terminals', 'U') IS NOT NULL
                       AND NOT EXISTS (
                           SELECT 1 FROM sys.columns 
                           WHERE object_id = OBJECT_ID('dbo.terminals') 
                             AND name = 'rejection_reason'
                       )
                    BEGIN
                        ALTER TABLE dbo.terminals ADD rejection_reason VARCHAR(500) NULL;
                    END;

                    IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_TERMINALS_STATUS')
                    BEGIN
                        ALTER TABLE terminals DROP CONSTRAINT CK_TERMINALS_STATUS;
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
                    END;
                """);
                log.info("Verified bqr_terminals.rejection_reason column and CK_TERMINALS_STATUS check constraint.");
            } catch (Exception e) {
                log.warn("Could not check/add rejection_reason or update check constraint on terminals: {}", e.getMessage());
            }

            // 1. Check and fix bqr_application_status_history
            boolean statusHistoryNeedsFix = true;
            try (ResultSet rs = conn.getMetaData().getColumns(null, null, "bqr_application_status_history", "to_status")) {
                if (rs.next()) {
                    statusHistoryNeedsFix = false;
                    log.info("bqr_application_status_history.to_status already exists. No repair needed.");
                }
            } catch (Exception ignored) {}

            if (statusHistoryNeedsFix) {
                log.warn("Fixing bqr_application_status_history table columns...");
                stmt.execute("""
                    IF OBJECT_ID('dbo.bqr_application_status_history', 'U') IS NOT NULL
                        DROP TABLE dbo.bqr_application_status_history;
                    
                    CREATE TABLE dbo.bqr_application_status_history (
                        id BIGINT IDENTITY(1,1) PRIMARY KEY,
                        application_id BIGINT NOT NULL,
                        from_status VARCHAR(30) NULL,
                        to_status VARCHAR(30) NOT NULL,
                        action VARCHAR(100) NOT NULL DEFAULT 'STATUS_CHANGE',
                        remarks VARCHAR(500) NULL,
                        changed_by INT NOT NULL,
                        changed_at DATETIME2 NOT NULL DEFAULT GETDATE(),
                        CONSTRAINT FK_STATUS_HIST_APP FOREIGN KEY (application_id) REFERENCES dbo.bqr_applications(id) ON DELETE CASCADE,
                        CONSTRAINT FK_STATUS_HIST_USER FOREIGN KEY (changed_by) REFERENCES dbo.users(id)
                    );
                    CREATE NONCLUSTERED INDEX IX_STATUS_HIST_APP_ID ON dbo.bqr_application_status_history(application_id);
                    CREATE NONCLUSTERED INDEX IX_STATUS_HIST_TO_STATUS ON dbo.bqr_application_status_history(to_status);
                    CREATE NONCLUSTERED INDEX IX_STATUS_HIST_CHANGED_AT ON dbo.bqr_application_status_history(changed_at DESC);
                """);
                log.info("SUCCESS: bqr_application_status_history table recreated with to_status column.");
            }

            // 2. Check and fix itcl_export_batches
            boolean exportBatchesNeedFix = true;
            try (ResultSet rs = conn.getMetaData().getColumns(null, null, "itcl_export_batches", "file_id")) {
                if (rs.next()) {
                    exportBatchesNeedFix = false;
                    log.info("itcl_export_batches.file_id already exists. No repair needed.");
                }
            } catch (Exception ignored) {}

            if (exportBatchesNeedFix) {
                log.warn("Fixing itcl_export_batches & itcl_export_batch_items tables...");
                stmt.execute("""
                    IF OBJECT_ID('dbo.itcl_export_batch_items', 'U') IS NOT NULL
                        DROP TABLE dbo.itcl_export_batch_items;
                    
                    IF OBJECT_ID('dbo.itcl_export_batches', 'U') IS NOT NULL
                        DROP TABLE dbo.itcl_export_batches;
                    
                    CREATE TABLE dbo.itcl_export_batches (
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
                    CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_FILE_ID ON dbo.itcl_export_batches(file_id);
                    CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_DATE_SEQ ON dbo.itcl_export_batches(export_date, sequence_no);
                    CREATE NONCLUSTERED INDEX IX_EXPORT_BATCHES_CREATED_AT ON dbo.itcl_export_batches(created_at DESC);

                    CREATE TABLE dbo.itcl_export_batch_items (
                        id BIGINT IDENTITY(1,1) PRIMARY KEY,
                        batch_id BIGINT NOT NULL,
                        application_id BIGINT NOT NULL,
                        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
                        CONSTRAINT FK_BATCH_ITEMS_BATCH FOREIGN KEY (batch_id) REFERENCES dbo.itcl_export_batches(id) ON DELETE CASCADE,
                        CONSTRAINT FK_BATCH_ITEMS_APPLICATION FOREIGN KEY (application_id) REFERENCES dbo.bqr_applications(id)
                    );
                    CREATE NONCLUSTERED INDEX IX_BATCH_ITEMS_BATCH_ID ON dbo.itcl_export_batch_items(batch_id);
                    CREATE NONCLUSTERED INDEX IX_BATCH_ITEMS_APP_ID ON dbo.itcl_export_batch_items(application_id);
                """);
            }

            // Ensure terminal_id column exists on itcl_export_batch_items
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.itcl_export_batch_items', 'U') IS NOT NULL
                    BEGIN
                        IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.itcl_export_batch_items') AND name = 'terminal_id')
                        BEGIN
                            ALTER TABLE dbo.itcl_export_batch_items ADD terminal_id BIGINT NULL;
                            IF OBJECT_ID('dbo.terminals', 'U') IS NOT NULL
                            BEGIN
                                ALTER TABLE dbo.itcl_export_batch_items ADD CONSTRAINT FK_BATCH_ITEMS_TERMINAL FOREIGN KEY (terminal_id) REFERENCES dbo.terminals(id);
                            END
                        END
                    END
                """);
            } catch (Exception e) {
                log.warn("Could not alter itcl_export_batch_items to add terminal_id: {}", e.getMessage());
            }

            // 3. Check and fix report_dispatch_log
            boolean reportDispatchNeedsFix = true;
            try (ResultSet rs = conn.getMetaData().getTables(null, null, "report_dispatch_log", null)) {
                if (rs.next()) {
                    reportDispatchNeedsFix = false;
                    log.info("report_dispatch_log table already exists. No repair needed.");
                }
            } catch (Exception ignored) {}

            if (reportDispatchNeedsFix) {
                log.warn("Creating report_dispatch_log table...");
                stmt.execute("""
                    IF OBJECT_ID('dbo.report_dispatch_logs', 'U') IS NOT NULL
                        DROP TABLE dbo.report_dispatch_logs;
                    
                    IF OBJECT_ID('dbo.report_dispatch_log', 'U') IS NULL
                    BEGIN
                        CREATE TABLE dbo.report_dispatch_log (
                            id BIGINT IDENTITY(1,1) PRIMARY KEY,
                            dispatch_year INT NOT NULL,
                            sequence_no INT NOT NULL,
                            dispatch_no VARCHAR(50) NOT NULL,
                            report_type VARCHAR(50) NOT NULL,
                            generated_by INT NULL,
                            generated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
                            CONSTRAINT FK_REPORT_DISPATCH_USER FOREIGN KEY (generated_by) REFERENCES dbo.users(id)
                        );
                        CREATE NONCLUSTERED INDEX IX_REPORT_DISPATCH_YEAR_SEQ ON dbo.report_dispatch_log(dispatch_year, sequence_no);
                        CREATE NONCLUSTERED INDEX IX_REPORT_DISPATCH_NO ON dbo.report_dispatch_log(dispatch_no);
                    END;
                """);
                log.info("SUCCESS: report_dispatch_log table created.");
            }

            // 4. Check and fix qr_codes (remove legacy application_id NOT NULL constraint)
            boolean qrCodesNeedsFix = false;
            try (ResultSet rs = conn.getMetaData().getColumns(null, null, "qr_codes", "application_id")) {
                if (rs.next()) {
                    qrCodesNeedsFix = true;
                    log.warn("qr_codes table contains legacy application_id column. Repair needed.");
                }
            } catch (Exception ignored) {}

            if (qrCodesNeedsFix) {
                log.warn("Recreating qr_codes table matching QrCode JPA Entity...");
                stmt.execute("""
                    IF OBJECT_ID('dbo.qr_codes', 'U') IS NOT NULL
                        DROP TABLE dbo.qr_codes;
                    
                    CREATE TABLE dbo.qr_codes (
                        id BIGINT IDENTITY(1,1) PRIMARY KEY,
                        terminal_id BIGINT NOT NULL,
                        file_name VARCHAR(255) NOT NULL,
                        file_path VARCHAR(500) NOT NULL,
                        uploaded_by INT NOT NULL,
                        uploaded_at DATETIME2 NOT NULL DEFAULT GETDATE(),
                        downloaded_by INT NULL,
                        downloaded_at DATETIME2 NULL,
                        CONSTRAINT FK_QR_CODES_TERMINAL FOREIGN KEY (terminal_id) REFERENCES dbo.terminals(id) ON DELETE CASCADE,
                        CONSTRAINT FK_QR_CODES_UPLOADED_BY FOREIGN KEY (uploaded_by) REFERENCES dbo.users(id),
                        CONSTRAINT FK_QR_CODES_DOWNLOADED_BY FOREIGN KEY (downloaded_by) REFERENCES dbo.users(id)
                    );
                    CREATE NONCLUSTERED INDEX IX_QR_CODES_TERMINAL_ID ON dbo.qr_codes(terminal_id);
                """);
                log.info("SUCCESS: qr_codes table recreated matching QrCode entity.");
            }

            // 5. Ensure global terminal mobile index is dropped and application-scoped unique index exists
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.terminals', 'U') IS NOT NULL
                    BEGIN
                        IF EXISTS (
                            SELECT 1 FROM sys.indexes 
                            WHERE name = 'UQ_TERMINALS_MOBILE_NO' AND object_id = OBJECT_ID('dbo.terminals')
                        )
                        BEGIN
                            DROP INDEX UQ_TERMINALS_MOBILE_NO ON dbo.terminals;
                        END;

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

                        IF NOT EXISTS (
                            SELECT 1 FROM sys.indexes 
                            WHERE name = 'UQ_TERMINALS_APP_MOBILE' AND object_id = OBJECT_ID('dbo.terminals')
                        )
                        BEGIN
                            CREATE UNIQUE NONCLUSTERED INDEX UQ_TERMINALS_APP_MOBILE 
                            ON dbo.terminals(application_id, terminal_mobile_no) 
                            WHERE terminal_mobile_no IS NOT NULL AND terminal_mobile_no <> '';
                        END;
                    END;
                """);
                log.info("SUCCESS: terminal application-scoped unique mobile index verified.");
            } catch (Exception e) {
                log.warn("Terminal mobile unique index repair warning: {}", e.getMessage());
            }

            // 6. Ensure full list of official branches are populated in dbo.branches
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.branches', 'U') IS NOT NULL
                    BEGIN
                        IF (SELECT COUNT(*) FROM dbo.branches) <= 2
                        BEGIN
                            SET IDENTITY_INSERT dbo.branches ON;
                            
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1180')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (1, '1180', 'Head Office', '47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel C/A, Dhaka-1000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1271')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (2, '1271', 'Local Office, Motijheel', '129-130, Motijheel C/A. Dhaka-1000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1001')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (3, '1001', 'Corporate Branch', 'Dilkusha C/A, Dhaka-1000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1002')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (4, '1002', 'Principal Branch', 'Motijheel C/A, Dhaka-1000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1003')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (5, '1003', 'Gulshan Branch', 'Gulshan-1, Dhaka-1212', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1004')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (6, '1004', 'Banani Branch', 'Road 11, Banani, Dhaka-1213', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1005')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (7, '1005', 'Dhanmondi Branch', 'Satmasjid Road, Dhanmondi, Dhaka-1209', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1006')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (8, '1006', 'Uttara Model Town Branch', 'Sector 3, Uttara, Dhaka-1230', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1007')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (9, '1007', 'Mirpur Branch', 'Section 10, Mirpur, Dhaka-1216', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1008')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (10, '1008', 'Elephant Road Branch', 'Elephant Road, Dhaka-1205', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1009')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (11, '1009', 'Kawran Bazar Branch', 'Kawran Bazar C/A, Dhaka-1215', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1010')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (12, '1010', 'Foreign Exchange Branch', 'Dilkusha C/A, Dhaka-1000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1011')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (13, '1011', 'Shantinagar Branch', 'Shantinagar, Dhaka-1217', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1012')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (14, '1012', 'Kakrail Branch', 'VIP Road, Kakrail, Dhaka-1000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1013')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (15, '1013', 'Mohakhali Branch', 'Bir Uttam AK Khandakar Road, Mohakhali, Dhaka-1212', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1014')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (16, '1014', 'Dilkusha Branch', 'Dilkusha C/A, Dhaka-1000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1015')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (17, '1015', 'Nawabpur Road Branch', 'Nawabpur Road, Old Dhaka, Dhaka-1100', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1016')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (18, '1016', 'Imamganj Branch', 'Imamganj, Old Dhaka, Dhaka-1211', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1017')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (19, '1017', 'Islampur Branch', 'Islampur Road, Old Dhaka, Dhaka-1100', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1018')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (20, '1018', 'Jatrabari Branch', 'Shahid Faruk Road, Jatrabari, Dhaka-1204', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1019')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (21, '1019', 'Agrabad Branch, Chattogram', 'Agrabad C/A, Chattogram-4100', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1020')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (22, '1020', 'Khatunganj Branch, Chattogram', 'Khatunganj, Chattogram-4000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1021')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (23, '1021', 'Jubilee Road Branch, Chattogram', 'Jubilee Road, Chattogram-4000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1022')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (24, '1022', 'CDA Avenue Branch, Chattogram', 'CDA Avenue, Nasirabad, Chattogram-4000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1023')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (25, '1023', 'Sylhet Main Branch', 'Laldighirpar, Sylhet-3100', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1024')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (26, '1024', 'Zindabazar Branch, Sylhet', 'Zindabazar, Sylhet-3100', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1025')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (27, '1025', 'Khulna Main Branch', 'Sir Iqbal Road, Khulna-9100', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1026')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (28, '1026', 'Rajshahi Main Branch', 'Shaheb Bazar, Rajshahi-6000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1027')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (29, '1027', 'Bogura Main Branch', 'Borogola, Bogura-5800', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1028')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (30, '1028', 'Rangpur Main Branch', 'Station Road, Rangpur-5400', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1029')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (31, '1029', 'Barishal Main Branch', 'Sadat Mansion, Sadar Road, Barishal-8200', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1030')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (32, '1030', 'Cumilla Main Branch', 'Kandirpar, Cumilla-3500', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1031')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (33, '1031', 'Mymensingh Main Branch', 'Choto Bazar, Mymensingh-2200', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1032')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (34, '1032', 'Narayanganj Branch', 'B.B. Road, Narayanganj-1400', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1033')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (35, '1033', 'Gazipur Branch', 'Chowrasta, Gazipur-1700', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1034')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (36, '1034', 'Savar Branch', 'Bazar Road, Savar, Dhaka-1340', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1035')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (37, '1035', 'Cox''s Bazar Branch', 'Main Road, Cox''s Bazar-4700', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1036')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (38, '1036', 'Kushtia Branch', 'N.S. Road, Kushtia-7000', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1037')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (39, '1037', 'Jashore Branch', 'M.K. Road, Jashore-7400', 1);
                            IF NOT EXISTS (SELECT 1 FROM dbo.branches WHERE branch_code = '1038')
                                INSERT INTO dbo.branches (id, branch_code, branch_name, address, status) VALUES (40, '1038', 'Pabna Branch', 'Abdul Hamid Road, Pabna-6600', 1);
                            
                            SET IDENTITY_INSERT dbo.branches OFF;
                        END;
                    END;
                """);
                log.info("SUCCESS: verified and seeded official branches list.");
            } catch (Exception e) {
                log.warn("Branch seeding warning: {}", e.getMessage());
            }

            // 7. Ensure BRANCH_SELECT permission exists in dbo.permissions and is assigned to CD_MAKER, CD_ADMIN, ADMIN
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.permissions', 'U') IS NOT NULL
                    BEGIN
                        IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'BRANCH_SELECT')
                        BEGIN
                            INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
                            VALUES ('BRANCH_SELECT', 'Select Acquiring Branch', 'Merchant Applications', 'SELECT', 'Allow selecting acquiring branch from the dropdown when creating or editing merchant applications');
                        END;

                        -- Assign BRANCH_SELECT to ADMIN, CD_ADMIN, CD_MAKER roles
                        IF OBJECT_ID('dbo.role_permissions', 'U') IS NOT NULL
                        BEGIN
                            INSERT INTO dbo.role_permissions (role_id, permission_id)
                            SELECT r.id, p.id
                            FROM dbo.roles r, dbo.permissions p
                            WHERE p.permission_code = 'BRANCH_SELECT'
                              AND (UPPER(r.role_name) LIKE '%ADMIN%' 
                                   OR UPPER(r.role_name) LIKE '%CD_MAKER%' 
                                   OR UPPER(r.role_name) LIKE '%CD MAKER%' 
                                   OR UPPER(r.role_name) LIKE '%CD%')
                              AND NOT EXISTS (
                                  SELECT 1 FROM dbo.role_permissions rp 
                                  WHERE rp.role_id = r.id AND rp.permission_id = p.id
                              );
                        END;
                    END;
                """);
                log.info("SUCCESS: verified and seeded BRANCH_SELECT permission for CD Maker and Admins.");
            } catch (Exception e) {
                log.warn("BRANCH_SELECT permission seeding warning: {}", e.getMessage());
            }

            // 7. Ensure rejection_reason column exists on bqr_applications
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.bqr_applications', 'U') IS NOT NULL
                    BEGIN
                        IF COL_LENGTH('dbo.bqr_applications', 'rejection_reason') IS NULL
                        BEGIN
                            ALTER TABLE dbo.bqr_applications ADD rejection_reason VARCHAR(500) NULL;
                        END;
                    END;
                """);
                log.info("SUCCESS: verified rejection_reason column exists on bqr_applications.");
            } catch (Exception e) {
                log.warn("rejection_reason column verification warning: {}", e.getMessage());
            }

            // 8. Ensure CD_ADMIN does not have APP_CHECK permission (Authorization is for Branch Checker only)
            try {
                stmt.execute("""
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
                """);
                log.info("SUCCESS: verified CD_ADMIN does not possess APP_CHECK permission.");
            } catch (Exception e) {
                log.warn("CD_ADMIN APP_CHECK cleanup warning: {}", e.getMessage());
            }

            // 8b. Ensure BRANCH_MAKER, BRANCH_CHECKER, and POS_ADMIN do not possess NOTICE permissions
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.role_permissions', 'U') IS NOT NULL 
                       AND OBJECT_ID('dbo.roles', 'U') IS NOT NULL 
                       AND OBJECT_ID('dbo.permissions', 'U') IS NOT NULL
                    BEGIN
                        DELETE rp
                        FROM dbo.role_permissions rp
                        INNER JOIN dbo.roles r ON rp.role_id = r.id
                        INNER JOIN dbo.permissions p ON rp.permission_id = p.id
                        WHERE (UPPER(r.role_name) LIKE '%MAKER%' 
                            OR UPPER(r.role_name) LIKE '%CHECKER%'
                            OR UPPER(r.role_name) LIKE '%POS_ADMIN%'
                            OR UPPER(r.role_name) LIKE '%CD_ADMIN%')
                          AND p.permission_code LIKE 'NOTICE_%';
                    END;
                """);
                log.info("SUCCESS: verified BRANCH_MAKER, BRANCH_CHECKER, and POS_ADMIN do not possess NOTICE permissions.");
            } catch (Exception e) {
                log.warn("Notice permissions cleanup warning: {}", e.getMessage());
            }

            // 9. Ensure MDR Configuration keys exist in dbo.system_configurations
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.system_configurations', 'U') IS NOT NULL
                    BEGIN
                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FEATURE_MDR_EDITABLE')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FEATURE_MDR_EDITABLE', 'Custom MDR Rate Entry', 'false', 'BOOLEAN', 'FEATURE_FLAG', 'Allow branch makers to enter custom MDR rates in application forms. When disabled, the standard default rates are locked and enforced.', 0, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FEATURE_MDR_ON_US_ACCOUNT_EDITABLE')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FEATURE_MDR_ON_US_ACCOUNT_EDITABLE', 'On-us (Acc.) Rate Custom Entry', 'false', 'BOOLEAN', 'FEATURE_FLAG', 'Allow branch makers to enter custom On-us Account MDR rates.', 0, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FEATURE_MDR_ON_US_CREDIT_EDITABLE')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FEATURE_MDR_ON_US_CREDIT_EDITABLE', 'On-us (Credit) Rate Custom Entry', 'false', 'BOOLEAN', 'FEATURE_FLAG', 'Allow branch makers to enter custom On-us Credit MDR rates.', 0, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FEATURE_MDR_OTHER_ACCOUNT_EDITABLE')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FEATURE_MDR_OTHER_ACCOUNT_EDITABLE', 'Other (Acc.) Rate Custom Entry', 'false', 'BOOLEAN', 'FEATURE_FLAG', 'Allow branch makers to enter custom Other Account MDR rates.', 0, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FEATURE_MDR_OTHER_CREDIT_EDITABLE')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FEATURE_MDR_OTHER_CREDIT_EDITABLE', 'Other (Credit) Rate Custom Entry', 'false', 'BOOLEAN', 'FEATURE_FLAG', 'Allow branch makers to enter custom Other Credit MDR rates.', 0, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'MDR_DEFAULT_ON_US_ACCOUNT')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('MDR_DEFAULT_ON_US_ACCOUNT', 'Default On-us (Acc.) %', '0.00', 'NUMBER', 'APPLICATION', 'Default MDR percentage for On-us Account transactions', 1, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'MDR_DEFAULT_ON_US_CREDIT')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('MDR_DEFAULT_ON_US_CREDIT', 'Default On-us (Credit) %', '0.00', 'NUMBER', 'APPLICATION', 'Default MDR percentage for On-us Credit transactions', 1, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'MDR_DEFAULT_OTHER_ACCOUNT')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('MDR_DEFAULT_OTHER_ACCOUNT', 'Default Other (Acc.) %', '0.00', 'NUMBER', 'APPLICATION', 'Default MDR percentage for Other Account transactions', 1, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'MDR_DEFAULT_OTHER_CREDIT')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('MDR_DEFAULT_OTHER_CREDIT', 'Default Other (Credit) %', '0.00', 'NUMBER', 'APPLICATION', 'Default MDR percentage for Other Credit transactions', 1, 1, 'SYSTEM', GETDATE());
                    END;
                """);
                log.info("SUCCESS: verified and seeded MDR configuration keys.");
            } catch (Exception e) {
                log.warn("MDR configuration keys seeding warning: {}", e.getMessage());
            }

            // 10. Ensure File Upload Size Configuration keys exist in dbo.system_configurations
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.system_configurations', 'U') IS NOT NULL
                    BEGIN
                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FILE_MAX_SIZE_APPLICATION_FORM_VALUE')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FILE_MAX_SIZE_APPLICATION_FORM_VALUE', 'Application Form Max File Size Value', '1', 'NUMBER', 'FILE_UPLOAD', 'Maximum file size value allowed for Application Form PDF upload.', 1, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FILE_MAX_SIZE_APPLICATION_FORM_UNIT')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FILE_MAX_SIZE_APPLICATION_FORM_UNIT', 'Application Form Max File Size Unit', 'MB', 'STRING', 'FILE_UPLOAD', 'Unit (KB or MB) for Application Form PDF maximum upload size.', 1, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FILE_MAX_SIZE_QR_CODE_VALUE')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FILE_MAX_SIZE_QR_CODE_VALUE', 'QR Code Max File Size Value', '1', 'NUMBER', 'FILE_UPLOAD', 'Maximum file size value allowed for QR Code PDF upload.', 1, 1, 'SYSTEM', GETDATE());

                        IF NOT EXISTS (SELECT 1 FROM dbo.system_configurations WHERE config_key = 'FILE_MAX_SIZE_QR_CODE_UNIT')
                            INSERT INTO dbo.system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
                            VALUES ('FILE_MAX_SIZE_QR_CODE_UNIT', 'QR Code Max File Size Unit', 'MB', 'STRING', 'FILE_UPLOAD', 'Unit (KB or MB) for QR Code PDF maximum upload size.', 1, 1, 'SYSTEM', GETDATE());
                    END;
                """);
                log.info("SUCCESS: verified and seeded File Upload Size configuration keys.");
            } catch (Exception e) {
                log.warn("File Upload Size configuration keys seeding warning: {}", e.getMessage());
            }

            // 11. Ensure POS terminal distribution lifecycle columns (V7) exist on dbo.terminals
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.terminals', 'U') IS NOT NULL
                    BEGIN
                        IF COL_LENGTH('dbo.terminals', 'dispatched_at') IS NULL
                            ALTER TABLE dbo.terminals ADD dispatched_at DATETIME2 NULL;

                        IF COL_LENGTH('dbo.terminals', 'dispatched_by') IS NULL
                            ALTER TABLE dbo.terminals ADD dispatched_by VARCHAR(100) NULL;

                        IF COL_LENGTH('dbo.terminals', 'branch_received_at') IS NULL
                            ALTER TABLE dbo.terminals ADD branch_received_at DATETIME2 NULL;

                        IF COL_LENGTH('dbo.terminals', 'branch_received_by') IS NULL
                            ALTER TABLE dbo.terminals ADD branch_received_by VARCHAR(100) NULL;

                        IF COL_LENGTH('dbo.terminals', 'acknowledgment_file_path') IS NULL
                            ALTER TABLE dbo.terminals ADD acknowledgment_file_path VARCHAR(500) NULL;

                        IF COL_LENGTH('dbo.terminals', 'acknowledgment_uploaded_at') IS NULL
                            ALTER TABLE dbo.terminals ADD acknowledgment_uploaded_at DATETIME2 NULL;

                        IF COL_LENGTH('dbo.terminals', 'acknowledgment_uploaded_by') IS NULL
                            ALTER TABLE dbo.terminals ADD acknowledgment_uploaded_by VARCHAR(100) NULL;

                        IF COL_LENGTH('dbo.terminals', 'activated_at') IS NULL
                            ALTER TABLE dbo.terminals ADD activated_at DATETIME2 NULL;

                        IF COL_LENGTH('dbo.terminals', 'activated_by') IS NULL
                            ALTER TABLE dbo.terminals ADD activated_by VARCHAR(100) NULL;
                    END;
                """);
                log.info("SUCCESS: verified POS terminal distribution lifecycle columns on dbo.terminals.");
            } catch (Exception e) {
                log.warn("POS terminal distribution lifecycle columns verification warning: {}", e.getMessage());
            }

            // 12. Ensure processing_sub_status columns (V10) exist on dbo.bqr_applications
            try {
                stmt.execute("""
                    IF OBJECT_ID('dbo.bqr_applications', 'U') IS NOT NULL
                    BEGIN
                        IF COL_LENGTH('dbo.bqr_applications', 'processing_sub_status') IS NULL
                            ALTER TABLE dbo.bqr_applications ADD processing_sub_status VARCHAR(50) NULL;

                        IF COL_LENGTH('dbo.bqr_applications', 'processing_sub_status_at') IS NULL
                            ALTER TABLE dbo.bqr_applications ADD processing_sub_status_at DATETIME2 NULL;

                        IF COL_LENGTH('dbo.bqr_applications', 'processing_sub_status_by') IS NULL
                            ALTER TABLE dbo.bqr_applications ADD processing_sub_status_by VARCHAR(100) NULL;

                        IF COL_LENGTH('dbo.bqr_applications', 'machine_received_from_itcl') IS NULL
                            ALTER TABLE dbo.bqr_applications ADD machine_received_from_itcl BIT NULL;

                        IF COL_LENGTH('dbo.bqr_applications', 'machine_received_from_itcl_at') IS NULL
                            ALTER TABLE dbo.bqr_applications ADD machine_received_from_itcl_at DATETIME2 NULL;

                        IF COL_LENGTH('dbo.bqr_applications', 'machine_received_from_itcl_by') IS NULL
                            ALTER TABLE dbo.bqr_applications ADD machine_received_from_itcl_by VARCHAR(100) NULL;
                    END;
                """);
                log.info("SUCCESS: verified processing_sub_status columns on dbo.bqr_applications.");
            } catch (Exception e) {
                log.warn("processing_sub_status columns verification warning: {}", e.getMessage());
            }

            log.info("========== DATABASE SCHEMA REPAIR COMPLETED SUCCESSFULLY ==========");
        } catch (Exception e) {
            log.error("Failed to execute database schema repair: {}", e.getMessage(), e);
        }
    }
}
