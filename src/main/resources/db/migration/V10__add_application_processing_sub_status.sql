-- Additive nullable columns for 6-status lifecycle & Processing sub-status tracking
-- Strictly additive & non-destructive so prior schema behavior remains 100% intact if reverted.

IF COL_LENGTH('dbo.bqr_applications', 'processing_sub_status') IS NULL
BEGIN
    ALTER TABLE dbo.bqr_applications ADD processing_sub_status VARCHAR(50) NULL;
END;
GO

IF COL_LENGTH('dbo.bqr_applications', 'processing_sub_status_at') IS NULL
BEGIN
    ALTER TABLE dbo.bqr_applications ADD processing_sub_status_at DATETIME2 NULL;
END;
GO

IF COL_LENGTH('dbo.bqr_applications', 'processing_sub_status_by') IS NULL
BEGIN
    ALTER TABLE dbo.bqr_applications ADD processing_sub_status_by VARCHAR(100) NULL;
END;
GO

IF COL_LENGTH('dbo.bqr_applications', 'machine_received_from_itcl') IS NULL
BEGIN
    ALTER TABLE dbo.bqr_applications ADD machine_received_from_itcl BIT NULL;
END;
GO

IF COL_LENGTH('dbo.bqr_applications', 'machine_received_from_itcl_at') IS NULL
BEGIN
    ALTER TABLE dbo.bqr_applications ADD machine_received_from_itcl_at DATETIME2 NULL;
END;
GO

IF COL_LENGTH('dbo.bqr_applications', 'machine_received_from_itcl_by') IS NULL
BEGIN
    ALTER TABLE dbo.bqr_applications ADD machine_received_from_itcl_by VARCHAR(100) NULL;
END;
GO
