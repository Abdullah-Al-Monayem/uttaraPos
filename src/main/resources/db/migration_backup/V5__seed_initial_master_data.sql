-- ============================================================================
-- V5: Seed Initial Master Data & Security RBAC Configuration
-- Database: SQL Server
-- POS Management System - Uttara Bank PLC
-- ============================================================================

-- ============================================================================
-- 1. SEED OFFICIAL BANK BRANCHES (40 Initial Outlets)
-- ============================================================================
SET IDENTITY_INSERT branches ON;

IF NOT EXISTS (SELECT 1 FROM branches WHERE id = 1)
BEGIN
    INSERT INTO branches (id, branch_code, branch_name, address, status)
    VALUES
        (1,  '1180', 'Head Office',               '47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel C/A, Dhaka-1000', 1),
        (2,  '1271', 'Local Office',              '129-130, Motijheel C/A. Dhaka-1000', 1);
END;

SET IDENTITY_INSERT branches OFF;

-- ============================================================================
-- 2. SEED SYSTEM ROLES & DEFAULT USERS
-- ============================================================================
SET IDENTITY_INSERT roles ON;

IF NOT EXISTS (SELECT 1 FROM roles WHERE id = 1)
BEGIN
    INSERT INTO roles (id, role_name, description, status)
    VALUES
        (1, 'ADMIN',          'System Administrator', 1),
        (2, 'BRANCH_MAKER',   'Branch Maker',         1),
        (3, 'CD_ADMIN',       'Card Division Admin',  1),
        (4, 'BRANCH_CHECKER', 'Branch Checker',       1),
        (5, 'AUDITOR',        'System Auditor',       1);
END;

SET IDENTITY_INSERT roles OFF;

-- Seed Default Administrative Users (Default password: 123)
SET IDENTITY_INSERT users ON;

IF NOT EXISTS (SELECT 1 FROM users WHERE id = 1)
BEGIN
    INSERT INTO users (id, employee_id, password, enabled, full_name, role_id, branch_id, password_change_required)
    VALUES
        (1, 'admin',   '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'System Admin', 1, NULL, 0),
        (2, 'maker',   '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'Branch Maker', 2, 2, 0),
        (3, 'cdadmin', '$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG', 1, 'CD Admin',     3, 1, 0);
END;

SET IDENTITY_INSERT users OFF;

-- ============================================================================
-- 3. SEED GEOGRAPHY (8 DIVISIONS & 64 DISTRICTS)
-- ============================================================================
IF NOT EXISTS (SELECT 1 FROM divisions WHERE id = 1)
BEGIN
    INSERT INTO divisions (id, division_name, division_code) VALUES
        (1, 'BARISAL', '1'),
        (2, 'CHITTAGONG', '2'),
        (3, 'DHAKA', '3'),
        (4, 'KHULNA', '4'),
        (5, 'RAJSHAHI', '5'),
        (6, 'RANGPUR', '6'),
        (7, 'SYLHET', '7'),
        (8, 'MYMENSINGH', '8');
END;

IF NOT EXISTS (SELECT 1 FROM districts WHERE district_name = 'DHAKA')
BEGIN
    INSERT INTO districts (district_name, district_code, division_id) VALUES
        ('BAGERHAT', '26', 4),
        ('BANDARBAN', '48', 2),
        ('BARGUNA', '42', 1),
        ('BARISAL', '43', 1),
        ('BHOLA', '41', 1),
        ('BOGURA', '28', 5),
        ('BRAHMANBARIA', '47', 2),
        ('CHANDPUR', '50', 2),
        ('CHAPAINAWABGANJ', '65', 5),
        ('CHITTAGONG', '51', 2),
        ('CHUADANGA', '18', 4),
        ('COX''S BAZAR', '55', 2),
        ('CUMILLA', '46', 2),
        ('DHAKA', '10', 3),
        ('DINAJPUR', '63', 6),
        ('FARIDPUR', '13', 3),
        ('FENI', '52', 2),
        ('GAIBANDHA', '58', 6),
        ('GAZIPUR', '8', 3),
        ('GOPALGANJ', '2', 3),
        ('HABIGANJ', '36', 7),
        ('JAMALPUR', '4', 8),
        ('JASHORE', '27', 4),
        ('JHALOKATI', '40', 1),
        ('JHENAIDAH', '25', 4),
        ('JOYPURHAT', '34', 5),
        ('KHAGRACHHARI', '49', 2),
        ('KHULNA', '19', 4),
        ('KISHOREGANJ', '3', 3),
        ('KURIGRAM', '60', 6),
        ('KUSHTIA', '23', 4),
        ('LAKSHMIPUR', '56', 2),
        ('LALMONIRHAT', '64', 6),
        ('MADARIPUR', '1', 3),
        ('MAGURA', '24', 4),
        ('MANIKGANJ', '7', 3),
        ('MEHERPUR', '22', 4),
        ('MOULVIBAZAR', '37', 7),
        ('MUNSHIGANJ', '14', 3),
        ('MYMENSINGH', '11', 8),
        ('NAOGAON', '29', 5),
        ('NARAIL', '21', 4),
        ('NARAYANGANJ', '12', 3),
        ('NARSINGDI', '15', 3),
        ('NATORE', '30', 5),
        ('NETRAKONA', '16', 8),
        ('NILPHAMARI', '61', 6),
        ('NOAKHALI', '54', 2),
        ('PABNA', '35', 5),
        ('PANCHAGARH', '62', 6),
        ('PATUAKHALI', '45', 1),
        ('PIROJPUR', '44', 1),
        ('RAJBARI', '5', 3),
        ('RAJSHAHI', '33', 5),
        ('RANGAMATI', '53', 2),
        ('RANGPUR', '59', 6),
        ('SATKHIRA', '20', 4),
        ('SHARIATPUR', '17', 3),
        ('SHERPUR', '6', 8),
        ('SIRAJGANJ', '31', 5),
        ('SUNAMGANJ', '38', 7),
        ('SYLHET', '39', 7),
        ('TANGAIL', '9', 3),
        ('THAKURGAON', '57', 6);
END;

-- ============================================================================
-- 4. SEED BUSINESS TYPES, TERMINAL TYPES & PAYMENT MODES
-- ============================================================================
IF NOT EXISTS (SELECT 1 FROM business_types WHERE id = 1)
BEGIN
    INSERT INTO business_types (id, description, status) VALUES
        (1, 'Hotel & Resort', 1),
        (2, 'Travel Agencies & Tour Operations', 1),
        (3, 'Supermarkets', 1),
        (4, 'Hospitals', 1),
        (5, 'Watch, Clock, Jewelry and Silverware Stores', 1),
        (6, 'Micro/Others', 1),
        (7, 'Grossary', 1),
        (8, 'Medicine', 1);
END;

IF NOT EXISTS (SELECT 1 FROM terminal_types WHERE id = 1)
BEGIN
    INSERT INTO terminal_types (id, merchant_type, status) VALUES
        (1, 'Regular Merchant', 1),
        (2, 'Micro Merchant', 1);
END;

IF NOT EXISTS (SELECT 1 FROM t_payment_modes WHERE id = 1)
BEGIN
    INSERT INTO t_payment_modes (id, payment_mode, status) VALUES
        (1, 'Own Account', 1),
        (2, 'IBFT', 1);
END;

-- ============================================================================
-- 5. SEED COMPLETE MERCHANT CATEGORY CODES (MCC CATALOG)
-- ============================================================================
IF NOT EXISTS (SELECT 1 FROM mcc_codes WHERE code = '5411')
BEGIN
    INSERT INTO mcc_codes (code, category_name) VALUES
        ('0742', 'Veterinary Services'),
        ('0763', 'Agricultural Cooperatives'),
        ('5013', 'Motor Vehicle Supplies and New Parts'),
        ('5021', 'Office and Commercial Furniture'),
        ('5039', 'Construction Materials (not elsewhere classified)'),
        ('5044', 'Photographic/Photocopy Equipment'),
        ('5045', 'Computers and Computer Peripheral Equipment'),
        ('5046', 'Commercial Equipment (not elsewhere classified)'),
        ('5047', 'Dental/Laboratory/Medical/Ophthalmic Hospital Equipment'),
        ('5051', 'Metal Service Centers'),
        ('5065', 'Electrical Parts and Equipment'),
        ('5072', 'Hardware Equipment and Supplies'),
        ('5074', 'Plumbing and Heating Equipment'),
        ('5085', 'Industrial Supplies'),
        ('5099', 'Durable Goods (not elsewhere classified)'),
        ('5111', 'Stationery/Office Supplies/Printing/Writing Paper'),
        ('5122', 'Drugs/Drug Proprietaries/Druggist Sundries'),
        ('5131', 'Piece Goods/Notions/Other Dry Goods'),
        ('5137', 'Men''s/Women''s/Children''s Uniforms and Commercial Clothing'),
        ('5139', 'Commercial Footwear'),
        ('5169', 'Chemicals and Allied Products (not elsewhere classified)'),
        ('5172', 'Petroleum and Petroleum Products'),
        ('5192', 'Books/Periodicals/Newspapers'),
        ('5193', 'Florists'' Supplies/Nursery Stock/Flowers'),
        ('5198', 'Paints/Varnishes/Supplies'),
        ('5199', 'Non-durable Goods (not elsewhere classified)'),
        ('5200', 'Home Supply Warehouse Stores'),
        ('5211', 'Lumber/Building Materials Stores'),
        ('5231', 'Glass/Paint/Wallpaper Stores'),
        ('5251', 'Hardware Stores'),
        ('5261', 'Nurseries/Lawn and Garden Supply Stores'),
        ('5271', 'Mobile Home Dealers'),
        ('5300', 'Wholesale Clubs'),
        ('5309', 'Duty Free Store'),
        ('5310', 'Discount Stores'),
        ('5311', 'Department Stores'),
        ('5331', 'Variety Stores'),
        ('5399', 'Misc. General Merchandise'),
        ('5411', 'Grocery Stores/Supermarkets'),
        ('5422', 'Freezer and Locker Meat Provisioners'),
        ('5441', 'Candy/Nut/Confectionery Stores'),
        ('5451', 'Dairy Products Stores'),
        ('5462', 'Bakeries'),
        ('5499', 'Misc. Food Stores - Convenience Stores/Markets'),
        ('5511', 'Car and Truck Dealers (New/Used) Sales/Service'),
        ('5521', 'Car and Truck Dealers (Used Only) Sales'),
        ('5531', 'Auto and Home Supply Stores'),
        ('5532', 'Automotive Tire Stores'),
        ('5533', 'Automotive Parts and Accessories Stores'),
        ('5541', 'Service Stations (Fuel)'),
        ('5542', 'Automated Fuel Dispensers'),
        ('5551', 'Boat Dealers'),
        ('5561', 'Motor Home and Recreational Vehicle Dealers'),
        ('5571', 'Motorcycle Shops and Dealers'),
        ('5599', 'Misc. Automotive/Aircraft/Farm Equipment Dealers'),
        ('5611', 'Men''s and Boys'' Clothing and Accessories Stores'),
        ('5621', 'Women''s Ready-to-Wear Stores'),
        ('5631', 'Women''s Accessory and Specialty Shops'),
        ('5641', 'Children''s and Infants'' Wear Stores'),
        ('5651', 'Family Clothing Stores'),
        ('5661', 'Shoe Stores'),
        ('5681', 'Furriers and Fur Shops'),
        ('5691', 'Men''s/Women''s Clothing Stores'),
        ('5697', 'Tailors/Seamstresses/Mending/Alterations'),
        ('5698', 'Wig and Toupee Stores'),
        ('5699', 'Misc. Apparel and Accessory Shops'),
        ('5712', 'Furniture/Home Furnishings Stores'),
        ('5713', 'Floor Covering Stores'),
        ('5714', 'Drapery/Window Covering and Upholstery Stores'),
        ('5718', 'Fireplace/Fireplace Screens/Accessories Stores'),
        ('5719', 'Misc. Home Furnishing Specialty Stores'),
        ('5722', 'Household Appliance Stores'),
        ('5732', 'Electronics Stores'),
        ('5733', 'Music Stores - Instruments/Pianos/Sheet Music'),
        ('5734', 'Computer Software Stores'),
        ('5735', 'Record Shops'),
        ('5811', 'Caterers'),
        ('5812', 'Eating Places and Restaurants'),
        ('5813', 'Drinking Places (Bars/Taverns/Nightclubs)'),
        ('5814', 'Fast Food Restaurants'),
        ('5912', 'Drug Stores and Pharmacies'),
        ('5921', 'Package Stores - Beer/Wine/Liquor'),
        ('5931', 'Used Merchandise and Secondhand Stores'),
        ('5932', 'Antique Shops'),
        ('5933', 'Pawn Shops'),
        ('5935', 'Wrecking and Salvage Yards'),
        ('5937', 'Antique Reproductions'),
        ('5940', 'Bicycle Shops - Sales and Service'),
        ('5941', 'Sporting Goods Stores'),
        ('5942', 'Book Stores'),
        ('5943', 'Stationery/Office/School Supply Stores'),
        ('5944', 'Jewelry/Watch/Clock/Silverware Stores'),
        ('5945', 'Hobby/Toy/Game Shops'),
        ('5946', 'Camera and Photographic Supply Stores'),
        ('5947', 'Gift/Card/Novelty/Souvenir Shops'),
        ('5948', 'Luggage and Leather Goods Stores'),
        ('5949', 'Sewing/Needlework/Fabric/Piece Goods Stores'),
        ('5950', 'Glassware/Crystal Stores'),
        ('5960', 'Direct Marketing - Insurance Services'),
        ('5962', 'Direct Marketing - Travel-Related Arrangement Services'),
        ('5964', 'Direct Marketing - Catalog Merchant'),
        ('5965', 'Direct Marketing - Combination Catalog and Retail'),
        ('5966', 'Direct Marketing - Outbound Telemarketing'),
        ('5967', 'Direct Marketing - Inbound Teleservices'),
        ('5968', 'Direct Marketing - Continuity/Subscription'),
        ('5969', 'Direct Marketing (not elsewhere classified)'),
        ('5970', 'Artist''s Supply and Craft Shops'),
        ('5971', 'Art Dealers and Galleries'),
        ('5972', 'Stamp and Coin Stores'),
        ('5973', 'Religious Goods Stores'),
        ('5975', 'Hearing Aids - Sales/Service/Supply Stores'),
        ('5976', 'Orthopedic Goods - Prosthetic Devices'),
        ('5977', 'Cosmetic Stores'),
        ('5978', 'Typewriter Stores'),
        ('5983', 'Fuel Dealers - Fuel Oil/Wood/Coal/LPG'),
        ('5992', 'Florists'),
        ('5993', 'Cigar Stores and Stands'),
        ('5994', 'News Dealers and Newsstands'),
        ('5995', 'Pet Shops/Pet Foods/Supplies'),
        ('5996', 'Swimming Pools - Sales/Service/Supplies'),
        ('5997', 'Electric Razor Stores'),
        ('5998', 'Tent and Awning Shops'),
        ('5999', 'Misc. and Specialty Retail Shops/Others'),
        ('6010', 'Financial Institutions - Manual Cash Disbursements'),
        ('6011', 'Financial Institutions - Automated Cash Disbursements'),
        ('6012', 'Financial Institutions - Merchandise and Services'),
        ('6051', 'Non-FI'),
        ('6300', 'Insurance Sales/Underwriting'),
        ('7011', 'Hotels/Motels/Resorts'),
        ('7012', 'Timeshares'),
        ('7032', 'Sporting/Recreation Camps'),
        ('7033', 'Trailer Parks and Campgrounds'),
        ('7210', 'Laundry/Cleaning Services'),
        ('7211', 'Laundries - Family and Commercial'),
        ('7216', 'Dry Cleaners'),
        ('7217', 'Carpet/Upholstery Cleaning'),
        ('7221', 'Photographic Studios'),
        ('7230', 'Barber and Beauty Shops'),
        ('7251', 'Shoe Repair/Hat Cleaning'),
        ('7261', 'Funeral Services and Crematories'),
        ('7273', 'Dating/Escort Services'),
        ('7276', 'Tax Preparation Services'),
        ('7277', 'Counseling Services'),
        ('7278', 'Buying/Shopping Services/Clubs'),
        ('7296', 'Clothing Rental'),
        ('7297', 'Massage Parlors'),
        ('7298', 'Health and Beauty Spas'),
        ('7299', 'Misc. Personal Services'),
        ('7311', 'Advertising Services'),
        ('7321', 'Consumer Credit Reporting Agencies'),
        ('7322', 'Debt Collection Agencies'),
        ('7333', 'Commercial Photography/Art/Graphics'),
        ('7338', 'Quick Copy/Repro/Blueprint'),
        ('7339', 'Secretarial Support Services'),
        ('7342', 'Exterminating and Disinfecting Services'),
        ('7349', 'Cleaning/Maintenance/Janitorial Services'),
        ('7361', 'Employment Agencies'),
        ('7372', 'Computer Programming/Data Processing'),
        ('7375', 'Information Retrieval Services'),
        ('7379', 'Computer Repair'),
        ('7392', 'Consulting/Public Relations Services'),
        ('7393', 'Detective/Protective/Security Services'),
        ('7394', 'Equipment Rental'),
        ('7395', 'Photofinishing Laboratories'),
        ('7399', 'Business Services (not elsewhere classified)'),
        ('7512', 'Car Rental Agencies'),
        ('7513', 'Truck/Utility Trailer Rentals'),
        ('7519', 'Motor Home/Recreational Vehicle Rentals'),
        ('7523', 'Parking Lots/Garages'),
        ('7531', 'Auto Body Repair Shops'),
        ('7534', 'Tire Retreading and Repair'),
        ('7535', 'Auto Paint Shops'),
        ('7538', 'Auto Service Shops'),
        ('7542', 'Car Washes'),
        ('7549', 'Towing Services'),
        ('7622', 'Electronics Repair Shops'),
        ('7623', 'Air Conditioning/Refrigeration Repair'),
        ('7629', 'Electrical/Small Appliance Repair'),
        ('7631', 'Watch/Clock/Jewelry Repair'),
        ('7641', 'Furniture Repair/Refinishing'),
        ('7692', 'Welding Services'),
        ('7699', 'Repair Shops (not elsewhere classified)'),
        ('7800', 'Government-Owned Lottery'),
        ('7801', 'Government-Licensed Online Casinos'),
        ('7829', 'Motion Picture/Video Tape Production/Distribution'),
        ('7832', 'Motion Picture Theaters'),
        ('7841', 'Video Tape Rental Stores'),
        ('7911', 'Dance Halls/Studios/Schools'),
        ('7922', 'Theatrical Producers/Ticket Agencies'),
        ('7929', 'Bands/Orchestras/Entertainers'),
        ('7932', 'Billiard/Pool Establishments'),
        ('7933', 'Bowling Alleys'),
        ('7941', 'Sports Clubs/Fields/Athletic Facilities'),
        ('7991', 'Tourist Attractions and Exhibits'),
        ('7992', 'Golf Courses - Public'),
        ('7993', 'Video Amusement Game Supplies'),
        ('7994', 'Video Game Arcades'),
        ('7995', 'Betting (including Lottery Tickets/Casino Gaming)'),
        ('7996', 'Amusement Parks/Circuses/Carnivals'),
        ('7997', 'Membership Clubs (Sports/Recreation/Athletic)'),
        ('7998', 'Aquariums/Seaquariums/Dolphinariums'),
        ('7999', 'Recreation Services (not elsewhere classified)'),
        ('8011', 'Doctors - Physicians (not elsewhere classified)'),
        ('8021', 'Dentists and Orthodontists'),
        ('8031', 'Osteopathic Physicians'),
        ('8041', 'Chiropractors'),
        ('8042', 'Optometrists and Ophthalmologists'),
        ('8043', 'Opticians/Optical Goods/Eyeglasses'),
        ('8049', 'Podiatrists and Chiropodists'),
        ('8050', 'Nursing/Personal Care Facilities'),
        ('8062', 'Hospitals'),
        ('8071', 'Medical/Dental Laboratories'),
        ('8099', 'Medical Services (not elsewhere classified)'),
        ('8111', 'Legal Services and Attorneys'),
        ('8211', 'Elementary/Secondary Schools'),
        ('8220', 'Colleges/Universities/Professional Schools'),
        ('8241', 'Correspondence Schools'),
        ('8244', 'Business/Secretarial Schools'),
        ('8249', 'Vocational/Trade Schools'),
        ('8299', 'Schools and Educational Services (not elsewhere classified)'),
        ('8351', 'Child Care Services'),
        ('8398', 'Charitable and Social Service Organizations'),
        ('8641', 'Civic/Social/Fraternal Associations'),
        ('8651', 'Political Organizations'),
        ('8661', 'Religious Organizations'),
        ('8675', 'Automobile Associations'),
        ('8699', 'Membership Organizations (not elsewhere classified)'),
        ('8734', 'Testing Laboratories (non-medical)'),
        ('8911', 'Architectural/Engineering/Surveying Services'),
        ('8931', 'Accounting/Auditing/Bookkeeping Services'),
        ('8999', 'Professional Services (not elsewhere classified)'),
        ('9211', 'Court Costs (including Alimony/Child Support)'),
        ('9222', 'Fines'),
        ('9311', 'Tax Payments'),
        ('9399', 'Government Services (not elsewhere classified)'),
        ('9402', 'Postal Services - Government Only'),
        ('4111', 'Local/Suburban Commuter Transport (Ferries)'),
        ('4112', 'Passenger Railways'),
        ('4121', 'Taxicabs and Limousines'),
        ('4131', 'Bus Lines'),
        ('4214', 'Motor Freight Carriers and Trucking'),
        ('4215', 'Courier Services - Air and Ground'),
        ('4225', 'Public Warehousing'),
        ('4411', 'Steamship and Cruise Lines'),
        ('4457', 'Boat Rentals and Leases'),
        ('4468', 'Marinas/Marine Service/Supplies'),
        ('4511', 'Airlines and Air Carriers'),
        ('4582', 'Airports/Flying Fields/Airport Terminals'),
        ('4722', 'Travel Agencies and Tour Operators'),
        ('4784', 'Tolls and Bridge Fees'),
        ('4789', 'Transportation Services (not elsewhere classified)'),
        ('4812', 'Telecommunication Equipment'),
        ('4814', 'Telecommunication Services'),
        ('4815', 'Monthly Summary Telephone Charges (VisaPhone)'),
        ('4816', 'Computer Network/Information Services'),
        ('4821', 'Telegraph Services'),
        ('4829', 'Money Transfer'),
        ('4899', 'Cable/Satellite/Other Pay TV/Radio'),
        ('4900', 'Utilities - Electric/Gas/Water/Sanitary');
END;

-- ============================================================================
-- 6. SEED GRANULAR PERMISSIONS & ROLE-PERMISSIONS MATRIX
-- ============================================================================
SET IDENTITY_INSERT permissions ON;

IF NOT EXISTS (SELECT 1 FROM permissions WHERE permission_code = 'APP_VIEW')
BEGIN
    INSERT INTO permissions (id, permission_code, permission_name, module_name, action_type, description) VALUES
        (1,  'APP_VIEW',        'View Applications',          'Merchant Applications', 'VIEW',     'View application list, details, and print views'),
        (2,  'APP_CREATE',      'Create Application',         'Merchant Applications', 'CREATE',   'Create new merchant applications and save drafts'),
        (3,  'APP_EDIT',        'Edit Application',           'Merchant Applications', 'EDIT',     'Edit existing or returned merchant applications'),
        (4,  'APP_DELETE',      'Delete Application',         'Merchant Applications', 'DELETE',   'Delete draft or returned merchant applications'),
        (5,  'APP_CHECK',       'Check & Verify Application', 'Merchant Applications', 'CHECK',    'Branch Checker verification, recommending, or returning applications'),
        (6,  'APP_APPROVE',     'Approve Application',        'Merchant Applications', 'APPROVE',  'CD Admin final approval, terminal assignment, and rejection'),
        (7,  'BRANCH_VIEW',     'View Branches',              'Branch Management',     'VIEW',     'View bank branch lists and branch details'),
        (8,  'BRANCH_CREATE',   'Create Branch',              'Branch Management',     'CREATE',   'Add new bank branches'),
        (9,  'BRANCH_EDIT',     'Edit Branch',                'Branch Management',     'EDIT',     'Edit branch details and activate/deactivate branches'),
        (10, 'BRANCH_DELETE',   'Delete Branch',              'Branch Management',     'DELETE',   'Delete bank branches'),
        (11, 'BRANCH_IMPORT',   'Bulk Import Branches',       'Branch Management',     'IMPORT',   'Bulk import bank branches via Excel spreadsheet'),
        (12, 'USER_VIEW',       'View Users',                 'User Management',       'VIEW',     'View system user accounts and employee IDs'),
        (13, 'USER_CREATE',     'Create User',                'User Management',       'CREATE',   'Create new system users with employee IDs'),
        (14, 'USER_EDIT',       'Edit User',                  'User Management',       'EDIT',     'Edit user profiles, roles, branch assignments, and passwords'),
        (15, 'USER_DELETE',     'Delete User',                'User Management',       'DELETE',   'Delete system user accounts'),
        (16, 'USER_IMPORT',     'Bulk Import Users',          'User Management',       'IMPORT',   'Bulk import system users via Excel spreadsheet'),
        (17, 'ROLE_VIEW',       'View Roles',                 'Role Management',       'VIEW',     'View system security roles and permissions'),
        (18, 'ROLE_CREATE',     'Create Role',                'Role Management',       'CREATE',   'Create new custom security roles'),
        (19, 'ROLE_EDIT',       'Edit Role',                  'Role Management',       'EDIT',     'Configure and update role permissions'),
        (20, 'ROLE_DELETE',     'Delete Role',                'Role Management',       'DELETE',   'Delete custom security roles'),
        (21, 'QR_VIEW',         'View QR & Terminals',        'QR & Terminals',        'VIEW',     'View merchant QR codes, PDF stands, and terminals'),
        (22, 'QR_GENERATE',     'Generate & Download QR',     'QR & Terminals',        'GENERATE', 'Generate, download, and print official Bangla QR images & stands'),
        (23, 'QR_UPLOAD',       'Upload Batch QR',            'QR & Terminals',        'UPLOAD',   'Upload batch QR code images for terminals'),
        (24, 'TERMINAL_MANAGE', 'Manage Terminals',           'QR & Terminals',        'MANAGE',   'Create and manage terminal IDs, status, and QR assignments'),
        (25, 'REPORT_VIEW',     'View Reports',               'Reports & Export',      'VIEW',     'View executive dashboards, statistics, and MIS reports'),
        (26, 'REPORT_EXPORT',   'Export Reports',             'Reports & Export',      'EXPORT',   'Export application reports to Excel and PDF'),
        (27, 'AUDIT_VIEW',      'View Audit Logs',            'Audit Trail',           'VIEW',     'View system activity logs and audit trails'),
        (28, 'ITCL_EXPORT',     'Batch Generator',            'Operations & Vendor',   'EXPORT',   'Generate and re-download vendor batch Excel files'),
        (29, 'CONFIG_VIEW',     'View Configurations',        'System Configuration',  'VIEW',     'View system settings, parameters, and feature flags'),
        (30, 'CONFIG_EDIT',     'Manage Configurations',      'System Configuration',  'EDIT',     'Add, modify, and enable/disable system feature flags and parameters'),
        (31, 'NOTICE_VIEW',     'View Notices',               'Notice & Instructions', 'VIEW',     'View published notices, guidelines, and download attached PDF circulars'),
        (32, 'NOTICE_CREATE',   'Create Notice',              'Notice & Instructions', 'CREATE',   'Publish new notices and attach PDF instruction documents'),
        (33, 'NOTICE_EDIT',     'Edit Notice',                'Notice & Instructions', 'EDIT',     'Modify existing notices, change priority, and update attachments'),
        (34, 'NOTICE_DELETE',   'Delete Notice',              'Notice & Instructions', 'DELETE',   'Delete or archive notices from the system');
END;

SET IDENTITY_INSERT permissions OFF;

-- Assign Default Permissions to Roles
-- ADMIN: All Permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name = 'ADMIN' OR r.role_name = 'ROLE_ADMIN')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);

-- CD_ADMIN: Operations, Review/Approval, ITCL Export, QR Management, Notices, Reports
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name = 'CD_ADMIN' OR r.role_name = 'ROLE_CD_ADMIN')
  AND p.permission_code IN (
      'APP_VIEW', 'APP_APPROVE', 'USER_VIEW', 'QR_VIEW', 'QR_GENERATE', 
      'QR_UPLOAD', 'TERMINAL_MANAGE', 'REPORT_VIEW', 'REPORT_EXPORT', 
      'ITCL_EXPORT', 'NOTICE_VIEW', 'NOTICE_CREATE', 'NOTICE_EDIT', 'NOTICE_DELETE'
  )
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);

-- BRANCH_MAKER: Application Create, Edit, View, QR View/Download, Notice View
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name = 'BRANCH_MAKER' OR r.role_name = 'ROLE_BRANCH_MAKER')
  AND p.permission_code IN ('APP_VIEW', 'APP_CREATE', 'APP_EDIT', 'APP_DELETE', 'QR_VIEW', 'QR_GENERATE', 'NOTICE_VIEW')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);

-- AUDITOR: View Only Access
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE (r.role_name = 'AUDITOR' OR r.role_name = 'ROLE_AUDITOR')
  AND p.permission_code IN ('APP_VIEW', 'BRANCH_VIEW', 'USER_VIEW', 'ROLE_VIEW', 'REPORT_VIEW', 'AUDIT_VIEW', 'NOTICE_VIEW')
  AND NOT EXISTS (SELECT 1 FROM role_permissions WHERE role_id = r.id AND permission_id = p.id);

-- ============================================================================
-- 7. SEED DYNAMIC SYSTEM CONFIGURATIONS & FEATURE FLAGS
-- ============================================================================
IF NOT EXISTS (SELECT 1 FROM system_configurations WHERE config_key = 'FEATURE_BRANCH_BULK_IMPORT')
BEGIN
    INSERT INTO system_configurations (config_key, display_name, config_value, config_type, category, description, is_enabled, is_editable, updated_by, updated_at)
    VALUES
        ('FEATURE_BRANCH_BULK_IMPORT', 'Bulk Branch Import', 'true', 'BOOLEAN', 'FEATURE_FLAG', 'Enable or disable Excel spreadsheet import for bank branches', 1, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_USER_BULK_IMPORT', 'Bulk User Import', 'true', 'BOOLEAN', 'FEATURE_FLAG', 'Enable or disable bulk Excel upload for system users', 1, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_APPLICATION_DRAFT_SAVE', 'Merchant Application Drafts', 'true', 'BOOLEAN', 'FEATURE_FLAG', 'Allow branch makers to save incomplete merchant applications as drafts', 1, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_REMOTE_BRANCH', 'Enable Remote Branch', 'true', 'BOOLEAN', 'FEATURE_FLAG', 'Allow merchants to register using remote bank branch accounts', 1, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_OWN_ACCOUNT_PAYMENT_METHOD', 'Own Account Payment Method', 'true', 'BOOLEAN', 'FEATURE_FLAG', 'Enable Own Account payment method option in merchant application', 1, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_IBFT_PAYMENT_METHOD', 'IBFT Payment Method', 'false', 'BOOLEAN', 'FEATURE_FLAG', 'Enable IBFT payment method option in merchant application', 0, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_ITCL_AUTO_EXPORT', 'ITCL Automated Export', 'false', 'BOOLEAN', 'FEATURE_FLAG', 'Enable automated scheduled batch processing and export to ITCL', 0, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_SMS_NOTIFICATION', 'SMS Notification Alerts', 'false', 'BOOLEAN', 'NOTIFICATION', 'Send SMS alerts to merchants on application approval, rejection, and QR readiness', 0, 1, 'SYSTEM', GETDATE()),
        ('FEATURE_EMAIL_NOTIFICATION', 'Email Notification Alerts', 'false', 'BOOLEAN', 'NOTIFICATION', 'Send email circulars and application updates to branch managers', 0, 1, 'SYSTEM', GETDATE()),
        ('ITCL_VENDOR_CODE', 'ITCL Vendor Identifier', 'ITCL_BQR_01', 'STRING', 'SYSTEM', 'Vendor system identifier for Bangla QR batch exchange protocol', 1, 1, 'SYSTEM', GETDATE()),
        ('SECURITY_MAX_LOGIN_ATTEMPTS', 'Max Login Attempts', '5', 'NUMBER', 'SECURITY', 'Number of consecutive failed login attempts before temporary lock', 1, 1, 'SYSTEM', GETDATE()),
        ('SECURITY_SESSION_TIMEOUT_MINUTES', 'Session Timeout (Minutes)', '30', 'NUMBER', 'SECURITY', 'Inactivity timeout duration in minutes before user session invalidation', 1, 1, 'SYSTEM', GETDATE()),
        ('SYSTEM_MAINTENANCE_MODE', 'System Maintenance Mode', 'false', 'BOOLEAN', 'SYSTEM', 'Put system in maintenance mode for scheduled database or core banking updates', 0, 1, 'SYSTEM', GETDATE()),
        ('APP_DEFAULT_DAILY_LIMIT', 'Default Daily Transaction Limit', '500000', 'NUMBER', 'APPLICATION', 'Default suggested daily transaction limit (in BDT) for new merchant registrations', 1, 1, 'SYSTEM', GETDATE()),
        ('APP_DEFAULT_MONTHLY_LIMIT', 'Default Monthly Transaction Limit', '15000000', 'NUMBER', 'APPLICATION', 'Default suggested monthly transaction limit (in BDT) for new merchant registrations', 1, 1, 'SYSTEM', GETDATE());
END;
