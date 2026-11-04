-- ============================================================================
-- V2: Geography & Reference Lookup Schema
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- 1. Divisions Table
IF OBJECT_ID('dbo.divisions', 'U') IS NULL
BEGIN
    CREATE TABLE divisions (
        id BIGINT PRIMARY KEY,
        division_name VARCHAR(100) NOT NULL,
        division_code VARCHAR(20) NOT NULL
    );
END;

-- 2. Districts Table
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

-- 3. Business Types Lookup Table
IF OBJECT_ID('dbo.business_types', 'U') IS NULL
BEGIN
    CREATE TABLE business_types (
        id BIGINT PRIMARY KEY,
        description VARCHAR(255) NOT NULL,
        status BIT NOT NULL DEFAULT 1
    );
END;

-- 4. Terminal Types Lookup Table
IF OBJECT_ID('dbo.terminal_types', 'U') IS NULL
BEGIN
    CREATE TABLE terminal_types (
        id BIGINT PRIMARY KEY,
        merchant_type VARCHAR(255) NOT NULL,
        status BIT NOT NULL DEFAULT 1
    );
END;

-- 5. Payment Modes Lookup Table
IF OBJECT_ID('dbo.t_payment_modes', 'U') IS NULL
BEGIN
    CREATE TABLE t_payment_modes (
        id BIGINT PRIMARY KEY,
        payment_mode VARCHAR(255) NOT NULL,
        status BIT NOT NULL DEFAULT 1
    );
END;

-- 6. Merchant Category Codes (MCC) Reference Table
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
