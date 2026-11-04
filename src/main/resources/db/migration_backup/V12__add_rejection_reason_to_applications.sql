-- ============================================================================
-- V12: Add rejection_reason column to bqr_applications
-- Separate maker application remarks from workflow rejection reasons
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

IF COL_LENGTH('dbo.bqr_applications', 'rejection_reason') IS NULL
BEGIN
    ALTER TABLE dbo.bqr_applications ADD rejection_reason VARCHAR(500) NULL;
END;
