-- ============================================================================
-- V3: Seed Default Users, Sample Merchants, Terminals & Initial POS Inventory
-- Database: Microsoft SQL Server
-- Project: uttara-pos (POS Management System - Uttara Bank PLC)
-- ============================================================================

SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- ============================================================================
-- 1. SEED DEFAULT SYSTEM USERS (Default password: 123)
-- Password Hash: $2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG
-- ============================================================================
SET IDENTITY_INSERT users ON;

IF NOT EXISTS (SELECT 1 FROM users WHERE id = 1)
BEGIN
    INSERT INTO users (
        id, employee_id, password, enabled, full_name, role_id, branch_id, 
        password_change_required, failed_login_attempts, created_at
    ) VALUES
        -- System Administrator
        (1, 'admin',        '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'System Administrator', 
         (SELECT id FROM roles WHERE role_name = 'ADMIN'), NULL, 0, 0, GETDATE()),
        
        -- Branch Maker (Assigned to Local Office - Branch 2)
        (2, 'maker',        '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Branch Maker User', 
         (SELECT id FROM roles WHERE role_name = 'BRANCH_MAKER'), 2, 0, 0, GETDATE()),

        -- Branch Checker (Assigned to Local Office - Branch 2)
        (3, 'checker',      '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Branch Checker User', 
         (SELECT id FROM roles WHERE role_name = 'BRANCH_CHECKER'), 2, 0, 0, GETDATE()),

        -- POS Admin (Card Division Admin - Head Office)
        (4, 'posadmin',     '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'POS Admin Officer', 
         (SELECT id FROM roles WHERE role_name = 'CD_ADMIN'), 1, 0, 0, GETDATE()),

        -- CD Admin alias
        (5, 'cdadmin',      '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Card Division Admin', 
         (SELECT id FROM roles WHERE role_name = 'CD_ADMIN'), 1, 0, 0, GETDATE()),

        -- Central Super Maker
        (6, 'supermaker',   '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Central Super Maker', 
         (SELECT id FROM roles WHERE role_name = 'SUPER_MAKER'), 1, 0, 0, GETDATE()),

        -- Central Super Checker
        (7, 'superchecker', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Central Super Checker', 
         (SELECT id FROM roles WHERE role_name = 'SUPER_CHECKER'), 1, 0, 0, GETDATE());
END;

SET IDENTITY_INSERT users OFF;
GO

-- ============================================================================
-- 2. SEED SAMPLE MERCHANT APPLICATIONS
-- ============================================================================
SET IDENTITY_INSERT bqr_applications ON;

IF NOT EXISTS (SELECT 1 FROM bqr_applications WHERE id = 1)
BEGIN
    INSERT INTO bqr_applications (
        id, application_no, agreement_date, branch_id, created_by, updated_by,
        merchant_name, owner_name, business_type, merchant_type, contact_no, email,
        company_address, contact_address, district, postal_code,
        payment_method, settlement_account, account_name,
        on_us_mdr_account, on_us_mdr_credit, other_mdr_account, other_mdr_credit,
        daily_limit, monthly_limit, fees_type,
        status, created_at
    ) VALUES
        (1, 'APP-2026-0001', '2026-01-15', 2, 2, NULL,
         'Apex Footwear Ltd', 'Syed Nasim Manzur', 'Shoe Stores', 'Regular Merchant', '01711000001', 'apex.motijheel@apex.com',
         '129-130 Motijheel C/A, Dhaka-1000', '129-130 Motijheel C/A, Dhaka-1000', 'DHAKA', '1000',
         'BEFTN', '12711110001234', 'Apex Footwear Ltd',
         0.50, 0.50, 1.00, 1.00, 1000000.00, 20000000.00, 'PERCENTAGE',
         'QR_CODE_DOWNLOADED', GETDATE()),

        (2, 'APP-2026-0002', '2026-01-20', 2, 2, NULL,
         'Bata Shoe Company (BD) Ltd', 'Ashfaq Rahman', 'Shoe Stores', 'Regular Merchant', '01711000002', 'bata.local@bata.com.bd',
         'Dilkusha C/A, Dhaka-1000', 'Dilkusha C/A, Dhaka-1000', 'DHAKA', '1000',
         'BEFTN', '12711110005678', 'Bata Shoe Company BD Ltd',
         0.50, 0.50, 1.00, 1.00, 1500000.00, 30000000.00, 'PERCENTAGE',
         'QR_CODE_DOWNLOADED', GETDATE()),

        (3, 'APP-2026-0003', '2026-02-01', 3, 1, NULL,
         'Shwapno Superstore', 'Sabbir Hasan Nasir', 'Grocery Stores/Supermarkets', 'Regular Merchant', '01711000003', 'shwapno.gulshan@acilogistics.net',
         'Navana Tower, Gulshan Avenue, Dhaka-1212', 'Navana Tower, Gulshan Avenue, Dhaka-1212', 'DHAKA', '1212',
         'BEFTN', '13111110009999', 'ACI Logistics Ltd (Shwapno)',
         0.50, 0.50, 1.00, 1.00, 2000000.00, 40000000.00, 'PERCENTAGE',
         'QR_CODE_DOWNLOADED', GETDATE()),

        (4, 'APP-2026-0004', '2026-02-10', 4, 1, NULL,
         'Aarong Lifestyle', 'Tamara Hasan Abed', 'Men''s/Women''s Clothing Stores', 'Regular Merchant', '01711000004', 'aarong.uttara@brac.net',
         'Sector 3, Uttara Commercial Area, Dhaka-1230', 'Sector 3, Uttara Commercial Area, Dhaka-1230', 'DHAKA', '1230',
         'BEFTN', '13151110008888', 'BRAC Aarong Ltd',
         0.50, 0.50, 1.00, 1.00, 2500000.00, 50000000.00, 'PERCENTAGE',
         'QR_CODE_DOWNLOADED', GETDATE()),

        (5, 'APP-2026-0005', '2026-02-15', 6, 2, NULL,
         'Agora Supermarket', 'Rahim Afroz Ltd', 'Grocery Stores/Supermarkets', 'Regular Merchant', '01711000005', 'agora.dhanmondi@agora.com.bd',
         'Road 27, Dhanmondi R/A, Dhaka-1209', 'Road 27, Dhanmondi R/A, Dhaka-1209', 'DHAKA', '1209',
         'BEFTN', '13251110007777', 'Agora Supermarket Ltd',
         0.50, 0.50, 1.00, 1.00, 1200000.00, 25000000.00, 'PERCENTAGE',
         'AUTHORIZED_BY_BRANCH', GETDATE()),

        (6, 'APP-2026-0006', '2026-03-01', 2, 2, NULL,
         'Lazz Pharma Ltd', 'Lutfor Rahman', 'Drug Stores and Pharmacies', 'Regular Merchant', '01711000006', 'lazz.motijheel@lazzpharma.com',
         'Motijheel Bus Stand, Dhaka-1000', 'Motijheel Bus Stand, Dhaka-1000', 'DHAKA', '1000',
         'BEFTN', '12711110004444', 'Lazz Pharma Ltd',
         0.50, 0.50, 1.00, 1.00, 800000.00, 15000000.00, 'PERCENTAGE',
         'SUBMITTED', GETDATE());
END;

SET IDENTITY_INSERT bqr_applications OFF;
GO

-- ============================================================================
-- 3. SEED INITIAL POS TERMINALS
-- ============================================================================
SET IDENTITY_INSERT terminals ON;

IF NOT EXISTS (SELECT 1 FROM terminals WHERE id = 1)
BEGIN
    INSERT INTO terminals (
        id, application_id, terminal_name, location, terminal_mobile_no, mcc,
        terminal_status, created_at
    ) VALUES
        -- Apex Footwear: 2 POS Terminals
        (1, 1, 'Apex POS Counter 01', 'Ground Floor Cashier, Motijheel', '01711000001', '5661', 'QR_CODE_DOWNLOADED', GETDATE()),
        (2, 1, 'Apex POS Counter 02', '1st Floor VIP Counter, Motijheel', '01711000011', '5661', 'QR_CODE_DOWNLOADED', GETDATE()),

        -- Bata Shoe Store: 1 POS Terminal
        (3, 2, 'Bata Express Counter', 'Main Cash Desk, Dilkusha', '01711000002', '5661', 'QR_CODE_DOWNLOADED', GETDATE()),

        -- Shwapno Superstore: 3 POS Terminals
        (4, 3, 'Shwapno POS Desk 01', 'Counter 1 Entrance, Gulshan', '01711000003', '5411', 'QR_CODE_DOWNLOADED', GETDATE()),
        (5, 3, 'Shwapno POS Desk 02', 'Counter 2 Grocery, Gulshan', '01711000031', '5411', 'QR_CODE_DOWNLOADED', GETDATE()),
        (6, 3, 'Shwapno POS Desk 03', 'Counter 3 Express, Gulshan', '01711000032', '5411', 'QR_CODE_DOWNLOADED', GETDATE()),

        -- Aarong Lifestyle: 2 POS Terminals
        (7, 4, 'Aarong Cash POS 01', 'Fashion Section Desk, Uttara', '01711000004', '5691', 'QR_CODE_DOWNLOADED', GETDATE()),
        (8, 4, 'Aarong Cash POS 02', 'Home & Handicrafts Desk, Uttara', '01711000041', '5691', 'QR_CODE_DOWNLOADED', GETDATE()),

        -- Agora Supermarket: 1 Terminal Pending CD Admin Approval
        (9, 5, 'Agora Checkout 01', 'Main Checkout, Dhanmondi', '01711000005', '5411', 'AUTHORIZED_BY_BRANCH', GETDATE()),

        -- Lazz Pharma: 1 Terminal Pending Branch Checker
        (10, 6, 'Lazz Pharma Cash Desk', 'Prescription Counter, Motijheel', '01711000006', '5912', 'PENDING_APPROVAL', GETDATE());
END;

SET IDENTITY_INSERT terminals OFF;
GO

-- ============================================================================
-- 4. SEED POS HARDWARE MACHINES INVENTORY
-- ============================================================================
SET IDENTITY_INSERT pos_machines ON;

IF NOT EXISTS (SELECT 1 FROM pos_machines WHERE id = 1)
BEGIN
    INSERT INTO pos_machines (
        id, serial_number, model_name, brand, pos_type, status,
        allocated_terminal_id, remarks, created_by, created_at
    ) VALUES
        -- Deployed / Allocated POS Machines
        (1,  'PAX-A920P-1001', 'PAX A920 Pro',  'PAX Technology', 'ANDROID_POS', 'ALLOCATED', 1, 'Allocated to Apex Counter 01', 'SYSTEM', GETDATE()),
        (2,  'PAX-A920P-1002', 'PAX A920 Pro',  'PAX Technology', 'ANDROID_POS', 'ALLOCATED', 2, 'Allocated to Apex Counter 02', 'SYSTEM', GETDATE()),
        (3,  'VERI-V200T-2001', 'Verifone V200T', 'Verifone',       'DESKTOP_POS', 'ALLOCATED', 3, 'Allocated to Bata Express Counter', 'SYSTEM', GETDATE()),
        (4,  'SUNMI-V2S-3001',  'Sunmi V2s',      'Sunmi',          'MOBILE_POS',  'ALLOCATED', 4, 'Allocated to Shwapno Counter 1', 'SYSTEM', GETDATE()),
        (5,  'SUNMI-V2S-3002',  'Sunmi V2s',      'Sunmi',          'MOBILE_POS',  'ALLOCATED', 5, 'Allocated to Shwapno Counter 2', 'SYSTEM', GETDATE()),
        (6,  'PAX-A920P-1003', 'PAX A920 Pro',  'PAX Technology', 'ANDROID_POS', 'ALLOCATED', 6, 'Allocated to Shwapno Counter 3', 'SYSTEM', GETDATE()),
        (7,  'ING-M5000-4001', 'Move 5000',      'Ingenico',       'MOBILE_POS',  'ALLOCATED', 7, 'Allocated to Aarong Desk 01', 'SYSTEM', GETDATE()),
        (8,  'ING-M5000-4002', 'Move 5000',      'Ingenico',       'MOBILE_POS',  'ALLOCATED', 8, 'Allocated to Aarong Desk 02', 'SYSTEM', GETDATE()),

        -- Available Stock in Central Inventory (Ready for Allocation)
        (9,  'PAX-A920P-1004', 'PAX A920 Pro',  'PAX Technology', 'ANDROID_POS', 'IN_STOCK', NULL, 'New stock received from vendor', 'SYSTEM', GETDATE()),
        (10, 'PAX-A920P-1005', 'PAX A920 Pro',  'PAX Technology', 'ANDROID_POS', 'IN_STOCK', NULL, 'New stock received from vendor', 'SYSTEM', GETDATE()),
        (11, 'VERI-V200T-2002', 'Verifone V200T', 'Verifone',       'DESKTOP_POS', 'IN_STOCK', NULL, 'Available in Head Office vault', 'SYSTEM', GETDATE()),
        (12, 'VERI-V200T-2003', 'Verifone V200T', 'Verifone',       'DESKTOP_POS', 'IN_STOCK', NULL, 'Available in Head Office vault', 'SYSTEM', GETDATE()),
        (13, 'SUNMI-V2S-3003',  'Sunmi V2s',      'Sunmi',          'MOBILE_POS',  'IN_STOCK', NULL, 'Ready for instant deployment', 'SYSTEM', GETDATE()),
        (14, 'NEWL-N910-5001',  'Newland N910',   'Newland',        'ANDROID_POS', 'IN_STOCK', NULL, 'Tested and configured', 'SYSTEM', GETDATE()),
        (15, 'PAX-A920P-1006', 'PAX A920 Pro',  'PAX Technology', 'ANDROID_POS', 'UNDER_MAINTENANCE', NULL, 'Printer mechanism under servicing', 'SYSTEM', GETDATE());
END;

SET IDENTITY_INSERT pos_machines OFF;
GO

-- ============================================================================
-- 5. SEED SIM CARDS INVENTORY
-- ============================================================================
SET IDENTITY_INSERT sim_cards ON;

IF NOT EXISTS (SELECT 1 FROM sim_cards WHERE id = 1)
BEGIN
    INSERT INTO sim_cards (
        id, mobile_number, iccid, operator, status,
        allocated_pos_machine_id, remarks, created_by, created_at
    ) VALUES
        -- Deployed SIM Cards (Allocated to POS Machines)
        (1,  '01711000001', '8988011234567890001', 'GRAMEENPHONE', 'ALLOCATED', 1, 'Dedicated M2M data SIM for Apex POS 01', 'SYSTEM', GETDATE()),
        (2,  '01711000011', '8988011234567890002', 'GRAMEENPHONE', 'ALLOCATED', 2, 'Dedicated M2M data SIM for Apex POS 02', 'SYSTEM', GETDATE()),
        (3,  '01811000002', '8988021234567890003', 'ROBI',         'ALLOCATED', 3, 'Dedicated M2M data SIM for Bata POS',    'SYSTEM', GETDATE()),
        (4,  '01911000003', '8988031234567890004', 'BANGLALINK',   'ALLOCATED', 4, 'Dedicated M2M data SIM for Shwapno 01',  'SYSTEM', GETDATE()),
        (5,  '01711000031', '8988011234567890005', 'GRAMEENPHONE', 'ALLOCATED', 5, 'Dedicated M2M data SIM for Shwapno 02',  'SYSTEM', GETDATE()),
        (6,  '01811000032', '8988021234567890006', 'ROBI',         'ALLOCATED', 6, 'Dedicated M2M data SIM for Shwapno 03',  'SYSTEM', GETDATE()),
        (7,  '01711000004', '8988011234567890007', 'GRAMEENPHONE', 'ALLOCATED', 7, 'Dedicated M2M data SIM for Aarong 01',   'SYSTEM', GETDATE()),
        (8,  '01911000041', '8988031234567890008', 'BANGLALINK',   'ALLOCATED', 8, 'Dedicated M2M data SIM for Aarong 02',   'SYSTEM', GETDATE()),

        -- Available SIM Cards in Stock
        (9,  '01711000099', '8988011234567890009', 'GRAMEENPHONE', 'IN_STOCK', NULL, 'M2M Corporate APN ready', 'SYSTEM', GETDATE()),
        (10, '01811000099', '8988021234567890010', 'ROBI',         'IN_STOCK', NULL, 'M2M Corporate APN ready', 'SYSTEM', GETDATE()),
        (11, '01911000099', '8988031234567890011', 'BANGLALINK',   'IN_STOCK', NULL, 'M2M Corporate APN ready', 'SYSTEM', GETDATE()),
        (12, '01511000099', '8988041234567890012', 'TELETALK',     'IN_STOCK', NULL, 'Teletalk data SIM pool',   'SYSTEM', GETDATE());
END;

SET IDENTITY_INSERT sim_cards OFF;
GO

-- ============================================================================
-- 6. SEED SAMPLE ROLL PAPER REQUISITIONS
-- ============================================================================
SET IDENTITY_INSERT roll_paper_requisitions ON;

IF NOT EXISTS (SELECT 1 FROM roll_paper_requisitions WHERE id = 1)
BEGIN
    INSERT INTO roll_paper_requisitions (
        id, requisition_no, branch_id, application_id, terminal_id, merchant_name,
        item_type, quantity_requested, quantity_approved, status,
        maker_user_id, maker_remarks,
        checker_user_id, checker_remarks, checker_action_at,
        pos_admin_user_id, pos_admin_remarks, pos_admin_action_at,
        dispatched_at, created_at
    ) VALUES
        -- Requisition 1: Delivered
        (1, 'REQ-2026-0001', 2, 1, 1, 'Apex Footwear Ltd',
         'ROLL_PAPER_57MM', 100, 100, 'DELIVERED',
         2, 'Monthly roll paper requirement for Apex Motijheel counters',
         3, 'Verified monthly volume and approved', DATEADD(day, -5, GETDATE()),
         4, 'Dispatched via courier consignment #UB-78912', DATEADD(day, -4, GETDATE()),
         DATEADD(day, -4, GETDATE()), DATEADD(day, -6, GETDATE())),

        -- Requisition 2: Dispatched
        (2, 'REQ-2026-0002', 3, 3, 4, 'Shwapno Superstore',
         'ROLL_PAPER_57MM', 150, 150, 'DISPATCHED',
         1, 'Urgent stock needed for weekend rush at Gulshan outlet',
         NULL, NULL, NULL,
         4, 'Approved in full and dispatched through Bank vehicle', DATEADD(day, -1, GETDATE()),
         DATEADD(day, -1, GETDATE()), DATEADD(day, -2, GETDATE())),

        -- Requisition 3: Pending Approval
        (3, 'REQ-2026-0003', 2, 2, 3, 'Bata Shoe Company (BD) Ltd',
         'ROLL_PAPER_80MM', 50, NULL, 'PENDING',
         2, 'Standard replenishment for Dilkusha branch desk',
         NULL, NULL, NULL,
         NULL, NULL, NULL,
         NULL, GETDATE());
END;

SET IDENTITY_INSERT roll_paper_requisitions OFF;
GO

