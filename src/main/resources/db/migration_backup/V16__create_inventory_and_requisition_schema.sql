-- POS Management System - Uttara Bank PLC
-- Migration: V16__create_inventory_and_requisition_schema.sql
-- Description: Create tables for POS Machines, SIM Cards, and Roll Paper Requisitions

-- 1. POS Machines Inventory Table
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'pos_machines')
BEGIN
    CREATE TABLE pos_machines (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        serial_number VARCHAR(100) NOT NULL,
        model_name VARCHAR(100) NOT NULL,
        brand VARCHAR(100) NULL,
        pos_type VARCHAR(50) NOT NULL DEFAULT 'ANDROID_POS', -- ANDROID_POS, DESKTOP_POS, MPOS
        status VARCHAR(30) NOT NULL DEFAULT 'IN_STOCK',      -- IN_STOCK, ALLOCATED, FAULTY, UNDER_MAINTENANCE, RETIRED
        allocated_terminal_id BIGINT NULL,
        remarks NVARCHAR(500) NULL,
        created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_by VARCHAR(50) NULL,
        updated_at DATETIME2 NULL,
        CONSTRAINT UQ_pos_machine_serial UNIQUE (serial_number),
        CONSTRAINT FK_pos_machine_terminal FOREIGN KEY (allocated_terminal_id) REFERENCES terminals(id)
    );

    CREATE INDEX IX_pos_machines_status ON pos_machines(status);
    CREATE INDEX IX_pos_machines_serial ON pos_machines(serial_number);
END;

-- 2. SIM Cards Inventory Table
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sim_cards')
BEGIN
    CREATE TABLE sim_cards (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        mobile_number VARCHAR(20) NOT NULL,
        iccid VARCHAR(30) NOT NULL,
        operator VARCHAR(50) NOT NULL,                  -- GRAMEENPHONE, ROBI, BANGLALINK, TELETALK
        status VARCHAR(30) NOT NULL DEFAULT 'IN_STOCK', -- IN_STOCK, ALLOCATED, SUSPENDED, DEACTIVATED
        allocated_pos_machine_id BIGINT NULL,
        remarks NVARCHAR(500) NULL,
        created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_by VARCHAR(50) NULL,
        updated_at DATETIME2 NULL,
        CONSTRAINT UQ_sim_card_mobile UNIQUE (mobile_number),
        CONSTRAINT UQ_sim_card_iccid UNIQUE (iccid),
        CONSTRAINT FK_sim_card_pos_machine FOREIGN KEY (allocated_pos_machine_id) REFERENCES pos_machines(id)
    );

    CREATE INDEX IX_sim_cards_status ON sim_cards(status);
    CREATE INDEX IX_sim_cards_mobile ON sim_cards(mobile_number);
END;

-- 3. Roll Paper & Supplies Requisitions Table
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'roll_paper_requisitions')
BEGIN
    CREATE TABLE roll_paper_requisitions (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        requisition_no VARCHAR(50) NOT NULL,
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
        created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
        updated_at DATETIME2 NULL,
        CONSTRAINT UQ_requisition_no UNIQUE (requisition_no),
        CONSTRAINT FK_requisition_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
        CONSTRAINT FK_requisition_application FOREIGN KEY (application_id) REFERENCES bqr_applications(id),
        CONSTRAINT FK_requisition_terminal FOREIGN KEY (terminal_id) REFERENCES terminals(id),
        CONSTRAINT FK_requisition_maker FOREIGN KEY (maker_user_id) REFERENCES users(id)
    );

    CREATE INDEX IX_requisitions_status ON roll_paper_requisitions(status);
    CREATE INDEX IX_requisitions_branch ON roll_paper_requisitions(branch_id);
END;

-- 4. Seed Permissions for Inventory & Requisitions
IF NOT EXISTS (SELECT 1 FROM permissions WHERE permission_code = 'INVENTORY_VIEW')
BEGIN
    INSERT INTO permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES 
        ('INVENTORY_VIEW', 'View Inventory', 'Inventory Management', 'VIEW', 'View POS machines and SIM cards inventory'),
        ('INVENTORY_MANAGE', 'Manage Inventory', 'Inventory Management', 'MANAGE', 'Add, update, and manage POS machines and SIM card stocks'),
        ('REQUISITION_VIEW', 'View Requisitions', 'Requisition Management', 'VIEW', 'View roll paper and consumable requisitions'),
        ('REQUISITION_CREATE', 'Create Requisition', 'Requisition Management', 'CREATE', 'Submit roll paper requisitions for merchants/terminals'),
        ('REQUISITION_APPROVE', 'Approve Requisition', 'Requisition Management', 'APPROVE', 'Approve and dispatch roll paper requisitions');
END;

-- Assign permissions to ADMIN and CD_ADMIN (POS Admin)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name IN ('ADMIN', 'ROLE_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN')
  AND p.permission_code IN ('INVENTORY_VIEW', 'INVENTORY_MANAGE', 'REQUISITION_VIEW', 'REQUISITION_APPROVE')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);

-- Assign permissions to BRANCH_MAKER and BRANCH_CHECKER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name IN ('BRANCH_MAKER', 'ROLE_BRANCH_MAKER')
  AND p.permission_code IN ('REQUISITION_VIEW', 'REQUISITION_CREATE')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.role_name IN ('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')
  AND p.permission_code IN ('REQUISITION_VIEW')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);
