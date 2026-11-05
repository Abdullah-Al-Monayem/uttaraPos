-- ============================================================================
-- V4: Restructure Application Form Schema according to official sample form
-- Project: uttara-pos (POS Management System - Uttara Bank PLC)
-- ============================================================================

SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. Add restructured Business Information & Business Details columns to bqr_applications
IF COL_LENGTH('dbo.bqr_applications', 'outlet_name') IS NULL
BEGIN
    ALTER TABLE bqr_applications ADD
        outlet_name NVARCHAR(150) NULL,
        outlet_address NVARCHAR(300) NULL,
        outlet_location VARCHAR(20) NOT NULL CONSTRAINT DF_BQR_APPS_OUTLET_LOC DEFAULT 'Urban',
        trade_license_no VARCHAR(50) NULL,
        tin VARCHAR(50) NULL,
        bin VARCHAR(50) NULL,
        sms_notification_mobile VARCHAR(20) NULL,
        head_office_address NVARCHAR(300) NULL,
        head_office_phone VARCHAR(20) NULL,
        head_office_email VARCHAR(100) NULL,
        contact_person_name NVARCHAR(150) NULL,
        contact_person_designation NVARCHAR(100) NULL,
        contact_person_post_location NVARCHAR(150) NULL,
        contact_person_phone VARCHAR(20) NULL,
        contact_person_email VARCHAR(100) NULL,
        proprietor_address NVARCHAR(300) NULL,
        proprietor_nid VARCHAR(30) NULL,
        proprietor_phone VARCHAR(20) NULL,
        proprietor_email VARCHAR(100) NULL,
        nature_of_business NVARCHAR(150) NULL,
        merchant_category_code VARCHAR(20) NULL,
        floor_area_sq_ft VARCHAR(50) NULL,
        space_ownership VARCHAR(20) NOT NULL CONSTRAINT DF_BQR_APPS_SPACE_OWN DEFAULT 'Owned',
        years_in_business INT NULL,
        years_at_present_address INT NULL,
        monthly_turnover DECIMAL(18,2) NULL,
        other_bank_pos VARCHAR(10) NOT NULL CONSTRAINT DF_BQR_APPS_OTHER_POS DEFAULT 'No',
        has_trade_license_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_TL DEFAULT 0,
        has_nid_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_NID DEFAULT 0,
        has_photo_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_PHOTO DEFAULT 0,
        has_bank_proof_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_BP DEFAULT 0,
        has_tin_cert_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_TIN DEFAULT 0,
        has_bin_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_BIN DEFAULT 0,
        has_partnership_deed_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_PD DEFAULT 0,
        has_other_doc BIT NOT NULL CONSTRAINT DF_BQR_APPS_DOC_OTH DEFAULT 0;
END;
GO

-- 2. Populate fallback data for existing rows so columns are not empty
UPDATE bqr_applications
SET 
    outlet_name = COALESCE(outlet_name, merchant_name),
    outlet_address = COALESCE(outlet_address, contact_address),
    head_office_address = COALESCE(head_office_address, company_address),
    proprietor_address = COALESCE(proprietor_address, contact_address),
    sms_notification_mobile = COALESCE(sms_notification_mobile, contact_no)
WHERE outlet_name IS NULL;
GO

-- 3. Create Supporting Required Documents Table
IF OBJECT_ID('dbo.application_documents', 'U') IS NULL
BEGIN
    CREATE TABLE application_documents (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        application_id BIGINT NOT NULL,
        document_type VARCHAR(50) NOT NULL, -- TRADE_LICENSE, NATIONAL_ID, PASSPORT_PHOTO, BANK_PROOF, TIN_CERTIFICATE, BIN, PARTNERSHIP_DEED, OTHERS
        file_name NVARCHAR(255) NOT NULL,
        file_path NVARCHAR(500) NOT NULL,
        file_size BIGINT NULL,
        content_type VARCHAR(100) NULL,
        uploaded_at DATETIME2 NOT NULL CONSTRAINT DF_APP_DOCS_UPLOADED_AT DEFAULT GETDATE(),
        CONSTRAINT FK_APP_DOCS_APPLICATION FOREIGN KEY (application_id) REFERENCES bqr_applications(id) ON DELETE CASCADE
    );

    CREATE NONCLUSTERED INDEX IX_APP_DOCS_APP_TYPE ON application_documents(application_id, document_type);
END;
GO

-- 4. Unlock MDR editable configuration in system_configurations by default for branch maker
UPDATE system_configurations
SET config_value = 'true', is_enabled = 1
WHERE config_key IN (
    'FEATURE_MDR_EDITABLE',
    'FEATURE_MDR_ON_US_ACCOUNT_EDITABLE',
    'FEATURE_MDR_ON_US_CREDIT_EDITABLE',
    'FEATURE_MDR_OTHER_ACCOUNT_EDITABLE',
    'FEATURE_MDR_OTHER_CREDIT_EDITABLE'
);

-- Ensure POS Admin default MDR guideline rates are preset if not already present
IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'MDR_DEFAULT_ON_US_ACCOUNT')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('MDR_DEFAULT_ON_US_ACCOUNT', 'Default On-us Account MDR (%)', '0.50', 'NUMBER', 'APPLICATION', 'POS Admin guideline default for On-us Account MDR', 1, 1, 'SYSTEM', GETDATE());
END
ELSE
BEGIN
    UPDATE system_configurations SET config_value = '0.50' WHERE config_key = 'MDR_DEFAULT_ON_US_ACCOUNT' AND (config_value IS NULL OR config_value = '0.00' OR config_value = '0');
END;

IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'MDR_DEFAULT_ON_US_CREDIT')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('MDR_DEFAULT_ON_US_CREDIT', 'Default On-us Credit MDR (%)', '0.50', 'NUMBER', 'APPLICATION', 'POS Admin guideline default for On-us Credit MDR', 1, 1, 'SYSTEM', GETDATE());
END
ELSE
BEGIN
    UPDATE system_configurations SET config_value = '0.50' WHERE config_key = 'MDR_DEFAULT_ON_US_CREDIT' AND (config_value IS NULL OR config_value = '0.00' OR config_value = '0');
END;

IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'MDR_DEFAULT_OTHER_ACCOUNT')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('MDR_DEFAULT_OTHER_ACCOUNT', 'Default Other Account MDR (%)', '1.00', 'NUMBER', 'APPLICATION', 'POS Admin guideline default for Other Account MDR', 1, 1, 'SYSTEM', GETDATE());
END
ELSE
BEGIN
    UPDATE system_configurations SET config_value = '1.00' WHERE config_key = 'MDR_DEFAULT_OTHER_ACCOUNT' AND (config_value IS NULL OR config_value = '0.00' OR config_value = '0');
END;

IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'MDR_DEFAULT_OTHER_CREDIT')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES ('MDR_DEFAULT_OTHER_CREDIT', 'Default Other Credit MDR (%)', '1.00', 'NUMBER', 'APPLICATION', 'POS Admin guideline default for Other Credit MDR', 1, 1, 'SYSTEM', GETDATE());
END
ELSE
BEGIN
    UPDATE system_configurations SET config_value = '1.00' WHERE config_key = 'MDR_DEFAULT_OTHER_CREDIT' AND (config_value IS NULL OR config_value = '0.00' OR config_value = '0');
END;
GO

