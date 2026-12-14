-- Additive table to persist POS Admin edits to the ITCL POS Configuration Form per application.
-- Merchant Info (Sl. No 1-10) and Terminal Info (Sl. No 7-9) are intentionally excluded (read-only).

IF OBJECT_ID('dbo.bqr_itcl_form_overrides', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.bqr_itcl_form_overrides (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        application_id BIGINT NOT NULL UNIQUE,
        mid VARCHAR(50) NULL,
        tid VARCHAR(100) NULL,
        number_of_terminals INT NULL,
        mcc_code VARCHAR(50) NULL,
        mdr_percent VARCHAR(20) NULL,
        terminal_type_bdt BIT NULL,
        terminal_type_usd BIT NULL,
        sim_gp BIT NULL,
        sim_blink BIT NULL,
        sim_robi BIT NULL,
        sim_airtel BIT NULL,
        sim_teletalk BIT NULL,
        terminal_brand VARCHAR(100) NULL,
        terminal_serial_no VARCHAR(255) NULL,
        network_onus BIT NULL,
        network_qcash BIT NULL,
        network_visa BIT NULL,
        network_mc BIT NULL,
        network_npsb BIT NULL,
        cap_magnetic_stripe BIT NULL,
        cap_chip_reader BIT NULL,
        cap_contactless BIT NULL,
        pin_mandatory BIT NULL,
        pin_and_without_pin BIT NULL,
        deployment_date VARCHAR(20) NULL,
        updated_at DATETIME2 NULL,
        updated_by VARCHAR(100) NULL,
        CONSTRAINT fk_itcl_override_application FOREIGN KEY (application_id) REFERENCES dbo.bqr_applications(id) ON DELETE CASCADE
    );
END;
GO
