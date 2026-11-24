-- ============================================================================
-- V5: Add Zone Management and Full Bank Network (Zones, Mapped Branches)
-- Database: Microsoft SQL Server
-- Project: uttara-pos (POS Management System - Uttara Bank PLC)
-- ============================================================================

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;

-- 1. CREATE ZONES TABLE
IF OBJECT_ID('dbo.zones', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.zones (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        zone_code VARCHAR(50) NOT NULL UNIQUE,
        zone_name VARCHAR(150) NOT NULL,
        description VARCHAR(255) NULL,
        status BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );

    CREATE NONCLUSTERED INDEX IX_ZONES_CODE ON dbo.zones(zone_code);
    CREATE NONCLUSTERED INDEX IX_ZONES_STATUS ON dbo.zones(status);
END;

-- 2. SEED OFFICIAL ZONES (16 Zones)
IF NOT EXISTS (SELECT 1 FROM dbo.zones WHERE zone_code = '0000')
BEGIN
    SET IDENTITY_INSERT dbo.zones ON;
    INSERT INTO dbo.zones (id, zone_code, zone_name, description, status) VALUES
        (1, '0000', 'Head Office', 'Uttara Bank PLC Head Office', 1),
        (2, '1000', 'Cumilla Zone', 'Uttara Bank PLC Cumilla Zone', 1),
        (3, '1100', 'Sylhet Zone', 'Uttara Bank PLC Sylhet Zone', 1),
        (4, '1180', 'Rajshahi Zone', 'Uttara Bank PLC Rajshahi Zone', 1),
        (5, '1200', 'Khulna Zone', 'Uttara Bank PLC Khulna Zone', 1),
        (6, '1271', 'Local Office', 'Uttara Bank PLC Local Office', 1),
        (7, '1300', 'Barishal Zone', 'Uttara Bank PLC Barishal Zone', 1),
        (8, '1400', 'Rajshahi Zone', 'Uttara Bank PLC Rajshahi Zone', 1),
        (9, '1500', 'Bogura Zone', 'Uttara Bank PLC Bogura Zone', 1),
        (10, '1545', 'Corporate', 'Uttara Bank PLC Corporate', 1),
        (11, '1600', 'Chattogram Zone', 'Uttara Bank PLC Chattogram Zone', 1),
        (12, '5000', 'Dhaka Central Zone', 'Uttara Bank PLC Dhaka Central Zone', 1),
        (13, '6000', 'Mymensingh Zone', 'Uttara Bank PLC Mymensingh Zone', 1),
        (14, '7000', 'Dhaka North Zone', 'Uttara Bank PLC Dhaka North Zone', 1),
        (15, '8000', 'Narayanganj Zone', 'Uttara Bank PLC Narayanganj Zone', 1),
        (16, '9000', 'Dhaka South Zone', 'Uttara Bank PLC Dhaka South Zone', 1);
    SET IDENTITY_INSERT dbo.zones OFF;
END;

-- 3. ENHANCE BRANCHES TABLE COLUMNS
IF COL_LENGTH('dbo.branches', 'zone_id') IS NULL
    ALTER TABLE dbo.branches ADD zone_id VARCHAR(50) NULL;

IF COL_LENGTH('dbo.branches', 'zone_name') IS NULL
    ALTER TABLE dbo.branches ADD zone_name VARCHAR(150) NULL;

IF COL_LENGTH('dbo.branches', 'routing_number') IS NULL
    ALTER TABLE dbo.branches ADD routing_number VARCHAR(30) NULL;

IF COL_LENGTH('dbo.branches', 'district') IS NULL
    ALTER TABLE dbo.branches ADD district VARCHAR(100) NULL;

IF COL_LENGTH('dbo.branches', 'phone') IS NULL
    ALTER TABLE dbo.branches ADD phone VARCHAR(50) NULL;

IF COL_LENGTH('dbo.branches', 'email') IS NULL
    ALTER TABLE dbo.branches ADD email VARCHAR(100) NULL;

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_BRANCHES_ZONE_ID' AND object_id = OBJECT_ID('dbo.branches'))
    CREATE NONCLUSTERED INDEX IX_BRANCHES_ZONE_ID ON dbo.branches(zone_id);

-- 4. SEED / MERGE OFFICIAL BRANCH NETWORK WITH ZONE MAPPINGS (318 Branches)
CREATE TABLE #temp_branches (
    id INT,
    branch_code NVARCHAR(50),
    branch_name NVARCHAR(150),
    routing_number NVARCHAR(30),
    district NVARCHAR(100),
    address NVARCHAR(500),
    phone NVARCHAR(50),
    email NVARCHAR(100),
    status BIT,
    zone_id NVARCHAR(50),
    zone_name NVARCHAR(150)
);

INSERT INTO #temp_branches (id, branch_code, branch_name, routing_number, district, address, phone, email, status, zone_id, zone_name) VALUES
(1, N'1180', N'Head Office', N'235261180', N'Dhaka', N'47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel C/A, Dhaka-1000', N'Head Office', NULL, 1, N'0000', N'Head Office'),
    (2, N'1271', N'Local Office', N'235261271', N'Dhaka', N'129-130, Motijheel C/A. Dhaka-1000', N'Local Office', NULL, 1, N'1271', N'Local Office'),
    (3, N'1181', N'Gulshan Branch', N'235261181', N'Dhaka', N'House-12, Road-11, Block-F, Gulshan-1, Dhaka-1212', NULL, NULL, 1, N'5000', N'Dhaka Central Zone'),
    (4, N'1182', N'Agrabad Corporate Branch', N'235261182', N'Chittagong', N'Agrabad C/A, Chittagong', NULL, NULL, 1, N'1600', N'Chattogram Zone'),
    (5, N'1183', N'Uttara Model Town Branch', N'235261183', N'Dhaka', N'Sector-3, Uttara, Dhaka-1230', NULL, NULL, 1, N'7000', N'Dhaka North Zone'),
    (6, N'0010', N'Khagrachari Branch', NULL, NULL, N'Khagrachari', N'Khagrachari Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (7, N'0018', N'Brahmanbaria Branch', NULL, NULL, N'Ahmed Manshion(1st Floor), Sarok Bazar,Brahmanbaria – 3400', N'Brahmanbaria Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (8, N'0019', N'Mudaforgonj Branch', NULL, NULL, N'Jabber Super Market, Mudaforgonj Bazar Union: Mudaforgonj, PS: Laksham', N'Mudaforgonj Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (9, N'0026', N'Dharkhar Branch', NULL, NULL, N'Tantor Bazar, Akhaura', N'Dharkhar Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (10, N'0027', N'Bandarban Branch', NULL, NULL, N'Bandarban', N'Bandarban Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (11, N'0029', N'Hatiya Branch', NULL, NULL, N'Noakhali', N'Hatiya Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (12, N'0030', N'Teknaf Branch', NULL, NULL, N'A. Salam Market, BGB Road, Teknaf', N'Teknaf Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (13, N'0034', N'Gopinathpur Branch', NULL, NULL, N'Gopinathpur, Kasba, Brahmanbaria-3464', N'Gopinathpur Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (14, N'0035', N'Chakaria Branch', NULL, NULL, N'Safe Ocean City (1st floor), Holding 1420, Ward 8, Chakaria, Cox''s Bazar', N'Chakaria Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (15, N'0036', N'Laksam Branch', NULL, NULL, N'Jalal Market, Bank Road, Daulatganj Bazar, Laksam, Cumilla -3570', N'Laksam Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (16, N'0042', N'Baraiyarhat Branch', NULL, NULL, N'Hawa Bhaban (Ground Floor), Baraiyarhat, Mirsarai,', N'Baraiyarhat Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (17, N'0059', N'Chandina Branch', NULL, NULL, N'Haji Abdul Hamid Member Market, Holding # 1218, Thana Road, Ward# 5, Chandina Pourashova, Chandina', N'Chandina Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (18, N'0067', N'Chandpur Branch', NULL, NULL, N'50/55 Akhanda Market,Cumilla Road, Chandpur-3600', N'Chandpur Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (19, N'0075', N'Companigonj Branch Cumilla', NULL, NULL, N'Haji Tower, Companigonj Bazar, Union: Nabipur (West), P.S.- Muradnagar', N'Companigonj Branch (Cumilla)', NULL, 1, N'1000', N'Cumilla Zone'),
    (20, N'0083', N'Halishahar Branch', NULL, NULL, N'N.N. Tower (1st Floor), P.C. Road, Holding # 1546, P.O:Rampur, P.S: Halishahar.', N'Halishahar Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (21, N'0117', N'Agrabad Branch', NULL, NULL, N'74, Agrabad C/A, G.P.O. Box No.: 756', N'Agrabad Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (22, N'0125', N'Chaktai Branch', NULL, NULL, N'19, New Chaktai, Chalpatti', N'Chaktai Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (23, N'0133', N'Sitakunda Branch', NULL, NULL, N'AZIZ MARKET (1ST FLOOR) 447 DT ROAD, SITAKUNDA,', N'Sitakunda Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (24, N'0141', N'Katghar Branch', NULL, NULL, N'Noor Shopping Centre, Holding No.: 988/1694 M.A Aziz Road, Word No.: 4, Chattogram City Corp.', N'Katghar Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (25, N'0158', N'Khatungonj Branch', NULL, NULL, N'M. J. Trade Centre (2nd floor), 263/284,  Khatungong, Chattogram-4000', N'Khatungonj Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (26, N'0165', N'Mohammadpur Branch', NULL, NULL, N'Baitul Falah Jame Masjid, Holding # 88/A Sher Shah Suri Road, Dhaka North City Corporation', N'Mohammadpur Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (27, N'0166', N'Laldighi Branch', NULL, NULL, N'120, Laldighi West, P.S.: Kotwali', N'Laldighi Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (28, N'0170', N'Ichhapura Branch', NULL, NULL, N'Ichhapura Chowrasta, Union: Ichhapura', N'Ichhapura Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (29, N'0172', N'Donia Branch', NULL, NULL, N'Shahjahan Plaza, 848/11 Zia Sarani Road Donia', N'Donia Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (30, N'0173', N'Mothkhola Branch', NULL, NULL, N'RFS Mothkhola Plaza, Mothkhola Bazar Mothkhola', N'Mothkhola Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (31, N'0174', N'Lalkhan Bazar Branch', NULL, NULL, N'Madina mansion(1st Floor), 597/576, Motijharna Road, Lalkhan Bazar', N'Lalkhan Bazar Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (32, N'0176', N'Kaligonj Branch', NULL, NULL, N'Awal Market, Union- Shuvaddya P.O. & P.S.- Keranigonj, Dhaka-1310', N'Kaligonj Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (33, N'0177', N'Circle-1 Branch', NULL, NULL, N'Giasuddin Tower, Holding-AV-3 1, G.S.C.A Bir Uttam Khandakar Sarak', N'Circle-1 Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (34, N'0178', N'Ashulia Branch', NULL, NULL, N'Bogbari Bazar,Ashulia, Savar, Dhaka', N'Ashulia Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (35, N'0179', N'Katiadi Branch', NULL, NULL, N'A.K.M Jaman Plaza, Holding No. 209/1,Betal Road Katiadi Pourasava', N'Katiadi Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (36, N'0181', N'Karimganj Branch', NULL, NULL, N'Hasna Plaza (1st Floor) Karimganj Bazar, Karimganj,', N'Karimganj Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (37, N'0182', N'Nasirabad Branch', NULL, NULL, N'Commerce View Complex (1st Floor), 191, CDA Avenue East Nasirabad', N'Nasirabad Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (38, N'0184', N'Ramdia Bazar Branch', NULL, NULL, N'Hazi Abul Kashem Bhaban (1st floor), Bethuri, Kashiani, Gopalgonj', N'Ramdia Bazar Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (39, N'0185', N'Araihazar Branch', NULL, NULL, N'Bhai Bhai Hazi Super Marker (1st Floor), Holding 377, Araihazar, Narayanganj', N'Araihazar Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (40, N'0190', N'Bandartila Branch', NULL, NULL, N'319/344, Jamal Shopping Centre(1st floor) Sailors Colony, EPZ, Chattogram.', N'Bandartila Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (41, N'0202', N'Sarojganj Branch', NULL, NULL, N'Sarojganj Branch,Sholok Super Market, 1st Floor, Sarojganj Bazar, Shankarchandra Union', N'Sarojganj Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (42, N'0208', N'Sadarghat Branch CTG', NULL, NULL, N'38, sadarghat Road', N'Sadarghat Branch(CTG)', NULL, 1, N'1600', N'Chattogram Zone'),
    (43, N'0216', N'Sheikh Mujib Road Branch', NULL, NULL, N'Saima Vhandar Market,H.309,W.24, Shekh Mujib Road Chattogram City Corporation, P.S.: Doublemooring', N'Sheikh Mujib Road Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (44, N'0224', N'Reazuddin Bazar Branch', NULL, NULL, N'1254, Reazuddin Bazar, Kotwaly', N'Reazuddin Bazar Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (45, N'0232', N'Jubilee Road Branch', NULL, NULL, N'Pedrollo Plaza (1st Floor), 5, Jubilee Road', N'Jubilee Road Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (46, N'0240', N'Sandwip Branch', NULL, NULL, N'Bismillah Plaza, Guptachara Sarak, Ward no. 08, Sandwip Pourashava, P.S.- Sandwip', N'Sandwip Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (47, N'0257', N'Chawk Bazar CTG Branch', NULL, NULL, N'Hossain Complex, Holding No. 404, Kapashgola Road Chattogram City Corporation', N'Chawk Bazar (CTG) Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (48, N'0265', N'Lohagara Branch', NULL, NULL, N'Al-Amin Shopping Complex ( 1st Floor ), P.O. & P.S.-Lohagara, Chattogram-4396', N'Lohagara Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (49, N'0281', N'Rangamati Branch', NULL, NULL, N'109, banarupa, Rangamati Sadar', N'Rangamati Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (50, N'0301', N'Chanchkoir Branch', NULL, NULL, N'SB Complex, H# 2780, Old Busstand,  Chowrasta Mor, Chanchkoir, Gurudaspur,', N'Chanchkoir Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (51, N'0303', N'Bhangura Branch', NULL, NULL, N'Mondol Plaza, Holding No. 263, College Road, Ward No. 8, Bhangura Pourasava,', N'Bhangura Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (52, N'0304', N'Keshorhat Branch', NULL, NULL, N'KESHORHAT BAZAR', N'Keshorhat Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (53, N'0315', N'Cumilla Branch', NULL, NULL, N'115/1-2, Nazrul Avenue, Ray Complex, Kandirpar', N'Cumilla Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (54, N'0323', N'Rajgonj Road Branch', NULL, NULL, N'Hazi Safar Ali Plaza(1st Floor), Rajganj Road, Chatipotti', N'Rajgonj Road Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (55, N'0331', N'BGSL Branch', NULL, NULL, N'Bakhrabad Gas System LTD. Complex , Chapapur', N'BGSL Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (56, N'0398', N'Cox''s Bazar Branch', NULL, NULL, N'Zia Complex, South Laldighirpar, Coxs Bazar-4700', N'Coxs Bazar Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (57, N'0409', N'Charfashion Branch', NULL, NULL, N'Thana Road, Charfashion Pourashava, Holding No.145 Word No. 04, P.S. Charfashion, P.O. Charfashion', N'Charfashion Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (58, N'0422', N'Birinchi Branch', NULL, NULL, N'Godum Quarter, Feni Sadar, Feni-3900', N'Birinchi Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (59, N'0430', N'Feni Branch', NULL, NULL, N'Jamuna Shopping Center (1st Floor) , 426-427-429, Trunk Road', N'Feni Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (60, N'0471', N'Habiganj Branch', NULL, NULL, N'Commercial Road( Post Office Road) Habiganj', N'Habiganj Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (61, N'0489', N'Mirpur Bazar Branch', NULL, NULL, N'Gani Jahan Complex(1st Floor), Mirpur Bazar, Bahubal', N'Mirpur Bazar Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (62, N'0497', N'Nabigonj Branch', NULL, NULL, N'Al-Hadi Plaza, Osmani Road, Nabiganj', N'Nabiganj Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (63, N'0501', N'Jaintapur Branch', NULL, NULL, N'A.K. Tower, Union- Nizpat P.O. & P.S.- Jaintapur, Sylhet.', N'Jaintapur Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (64, N'0502', N'Chunarughat Branch', NULL, NULL, N'Habiganj', N'Chunarughat Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (65, N'0539', N'Laxmipur Branch', NULL, NULL, N'Siddique Tower (1st Floor),  Uttar Bazar Main Road', N'Laxmipur Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (66, N'0547', N'Chandragonj Branch', NULL, NULL, N'Chandragonj Bazar,Chandragonj, Laxmipur-3708 Laxmipur Sadar,', N'Chandragonj Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (67, N'0554', N'Raipur Branch', NULL, NULL, N'mujib Plaza (1st Floor), P.O.: Raipur', N'Raipur Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (68, N'0570', N'Moulvibazar Branch Sylhet', NULL, NULL, N'Western Plaza(1st Florr), Central Road', N'Moulvibazar Branch (Sylhet)', NULL, 1, N'1100', N'Sylhet Zone'),
    (69, N'0588', N'Sreemangal Branch', NULL, NULL, N'Rashid Market (1st Floor), Station Road, Chowmuhana, Sreemangal', N'Sreemangal Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (70, N'0596', N'Mostafapur Branch', NULL, NULL, N'Vision Complex (1st Floor), Sreemangal Road, P.O.: Moulvibazar, P.S.: Moulvibazar.', N'Mostafapur Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (71, N'0601', N'Panchagarh Branch', NULL, NULL, N'Holding No.1524, Kadomtola Road, Ward No. 03, Panchagarh Paurasova', N'Panchagarh Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (72, N'0604', N'Baralekha Branch', NULL, NULL, N'Hazi Memorial Market (1st Floor), Modda Bazar, Baralekha,', N'Barlekha Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (73, N'0638', N'Chowmuhani Branch', NULL, NULL, N'124, Kalitola Road, Haque Building, Chowmuhoni Pouroshova, Begumgonj.', N'Chowmuhani Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (74, N'0653', N'Begumganj Branch', NULL, NULL, N'Noakhali Zilla Parishad, Super Market Building, Begumganj Chowrasta, Noakhali-3821', N'Begumganj Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (75, N'0679', N'Sonapur Branch', NULL, NULL, N'Sonapur P.O.- Sonapur, Noakhali-3800', N'Sonapur Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (76, N'0687', N'Maijdee Court Branch', NULL, NULL, N'Main Road, Maijdee Court', N'Maijdee Court Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (77, N'0695', N'Basurhat Branch', NULL, NULL, N'Mohammadi Super Market (1st Floor), P.O: Basurhat; P.S: Companigonj; Dist: Noakhali', N'Basurhat Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (78, N'0701', N'Charpara Branch', NULL, NULL, N'Abdullah Complex, 1st Floor, 12 No. Purohitpara,', N'Charpara Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (79, N'0702', N'Bhaluka Branch', NULL, NULL, N'Roy Marker (1st floor), Panchrastar More, Bazar Road, Bhaluka, Mymensingh', N'Bhaluka Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (80, N'0711', N'Patiya Branch', NULL, NULL, N'Tayabia Market (1st Floor), Station Road, Patiya', N'Patiya Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (81, N'0737', N'Jagannathpur Branch', NULL, NULL, N'Habibur Mansion (1st Floor), Chilaura Point Jogannathpur', N'Jagannathpur Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (82, N'0745', N'Sunamganj Branch', NULL, NULL, N'Hotel Palace, Holding No.0717-00,  Station Road (Major Ikbal Road),', N'Sunamganj Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (83, N'0752', N'Chhatak Branch', NULL, NULL, N'Mehtaj Shopping City (1st Floor), Gilrs High School Road, Chhatak', N'Chhatak Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (84, N'0778', N'Beani Bazar Branch', NULL, NULL, N'Shapla Mansion (1st Floor), Beanibazar', N'Beani Bazar Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (85, N'0786', N'Bishwanath Branch', NULL, NULL, N'Latifullah Market (1st Floor) Bishwanath  Puranabazar,Jagannathpur Road, Bishwanath', N'Bishwanath Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (86, N'0794', N'Dhaka Dakshin Branch', NULL, NULL, N'Ali Market and Oli Bhaban (1st Floor) Dhakadakshin Bazar, Golapganj', N'Dhaka Dakshin Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (87, N'0802', N'Fenchuganj Branch', NULL, NULL, N'A Sattar Shopping Complex (1st Floor), Thana Road, Fenchuganj', N'Fenchuganj Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (88, N'0810', N'Goala Bazar Branch', NULL, NULL, N'Umpara Bhaban (1st Flooe), P.O.: Goala Bazar P.S.: Osmaninagar', N'Goala Bazar Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (89, N'0836', N'Laldighirpar Branch', NULL, NULL, N'Ali Biponi (1st Floor), Ladighirpar', N'Laldighirpar Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (90, N'0844', N'Nazir Bazar Branch', NULL, NULL, N'Juber Mansion (1st Floor), P.O.: Nazir Bazar P.S.: South Surma', N'Nazir Bazar Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (91, N'0851', N'Sylhet Branch', NULL, NULL, N'Shahir Plaza (1st Floor), East Zindabazar', N'Sylhet Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (92, N'0869', N'Ambarkhana Branch', NULL, NULL, N'Eastern Plaza (1st Floor), Airport Road, Ambarkhana', N'Ambarkhana Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (93, N'0877', N'Shahjalal Uposhahar Branch', NULL, NULL, N'Nahar Shopping Complex (1st Floor), 2443, Subhanighat Point, Sylhet Sadar', N'Shahjalal Uposhahar Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (94, N'0885', N'Kulaura Branch', NULL, NULL, N'M.R.H. Shopping City (1st Floor), Dhaka-Sylhet Main Road, P.S./P.O.: Kulaura', N'Kulaura Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (95, N'0893', N'Companigonj Branch Sylhet', NULL, NULL, N'Companyganj, Sylhet', N'Companigonj Branch (Sylhet)', NULL, 1, N'1100', N'Sylhet Zone'),
    (96, N'1001', N'Matiranga Sub Branch', NULL, NULL, N'B-Nabab Shoping Coplex 1st Floor Matiranga Pourasova PO,PS-Matiranga Matiranga-4450', N'Matiranga Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (97, N'1002', N'Ramgarh Sub Branch', NULL, NULL, N'Yousuf Market (1st floor), 504, RamgarhBazar Road, Ramgarh, Khagrachari', N'Ramgarh Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (98, N'1016', N'Amin Bazar Branch', NULL, NULL, N'Afzal Bepari Market, P.O.: Amin Bazar P.S.: Savar', N'Amin Bazar Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (99, N'1024', N'Aulad Hossain Market Branch', NULL, NULL, N'104, Airport Road, Aulad Hossain Market(1st Floor) Tejgaon', N'Aulad Hossain Market Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (100, N'1032', N'Azimpur Branch', NULL, NULL, N'48, Azimpur Road', N'Azimpur Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (101, N'1034', N'Bibirhat Branch', NULL, NULL, N'12-13, NF Market, Eidgaon Road, Fatikchari, Chattogram', N'Bibirhat Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (102, N'1040', N'Banga Bandhu Avenue Branch', NULL, NULL, N'12 Banga Bandhu Avenue', N'Banga Bandhu Avenue Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (103, N'1057', N'Babu Bazar Branch', NULL, NULL, N'3/4/A, Gopinath Dutta Kabiraj Street', N'Babu Bazar Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (104, N'1065', N'Chawk Bazar DHK Branch', NULL, NULL, N'5, Begum Bazar', N'Chawk Bazar (DHK) Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (105, N'1073', N'Shyamoli Branch', NULL, NULL, N'Pisci Culture Bhaban (1st Floor),  14, Shyamoli, Mohammadpur, Dhaka-1207', N'Shyamoli Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (106, N'1081', N'Hotel Intercontinental Branch', NULL, NULL, N'Sheraton Hotel Building,1, Minto Road, Shahbagh', N'Hotel Intercontinental Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (107, N'1099', N'Dholaikhal Branch', NULL, NULL, N'30/1, Lalmohan Saha Street,  Dholaikhal', N'Dholaikhal Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (108, N'1107', N'Dilkusha Branch', NULL, NULL, N'42, Dilkusha, C/A', N'Dilkusha Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (109, N'1115', N'Elephant Road Branch', NULL, NULL, N'Alishan Complex (1st Floor), 300, Elephant Road', N'Elephant Road Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (110, N'1123', N'English Road Branch', NULL, NULL, N'9/A, Malitola Lane (North South Road),', N'English Road Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (111, N'1131', N'Fakirapool Branch', NULL, NULL, N'Sky View Trade Valley, Holding No- 66/1(1st Floor) Word No- 13, V.I.P. Road, Dhaka South City Corp.', N'Fakirapool Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (112, N'1149', N'Postogola Branch', NULL, NULL, N'16/1, New Jurain, buriganga Setu market, Shyampur', N'Postagola Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (113, N'1156', N'AERE EPZ Branch', NULL, NULL, N'P.O.: Dhaka EPZ, Dhamsona, P.S.: Ashulia, Savar', N'AERE EPZ Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (114, N'1164', N'Green Road Branch', NULL, NULL, N'77, Green Road (1st Floor),  Farmgate', N'Green Road Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (115, N'1172', N'Hatkhola Branch', NULL, NULL, N'Lily Garden (1st floor), 29/4, K.M. Das Lane, Dhaka City Corporation, P.O.- Warri, P.S.-Sutrapur', N'Hatkhola Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (116, N'1198', N'Imamgonj Branch', NULL, NULL, N'28, Imamganj', N'Imamgonj Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (117, N'1206', N'Islampur Branch', NULL, NULL, N'95, Islampur Road', N'Islampur Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (118, N'1214', N'Jatrabari Branch', NULL, NULL, N'88/3,North Jatrabari(1st floor)', N'Jatrabari Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (119, N'1222', N'Joar Shahara Branch', NULL, NULL, N'5, Kabi Faruque Swarani, Nikunja-2,', N'Joar Shahara Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (120, N'1230', N'Johnson Road Branch', NULL, NULL, N'Uttara Bank Limited, Johnson Road Branch, 31 Johnson Road, Dhaka-1100', N'Johnson Road Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (121, N'1248', N'Kalabagan Branch', NULL, NULL, N'157, Lake Circus,Mirpur Road,  Kalabagan,', N'Kalabagan Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (122, N'1255', N'Ladies Branch', NULL, NULL, N'Girls Guide Building, 1, New Baily Road', N'Ladies Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (123, N'1263', N'Rokeya Sarani Branch', NULL, NULL, N'1038, Shewrapara, Begum Rokeya Sarani Mirpur', N'Rokeya Sarani Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (124, N'1289', N'Sadarghat Branch DHK', NULL, NULL, N'Rahmatullah Mansion, 5/1/1, Simpson Road sadarghat', N'Sadarghat Branch (DHK)', NULL, 1, N'9000', N'Dhaka South Zone'),
    (125, N'1297', N'Malibagh Chowdhury Para Branch', NULL, NULL, N'90-B, Malibagh Chowdhury Para, Dhaka-1200', N'Malibagh Chowdhury Para Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (126, N'1305', N'Mugdapara Branch', NULL, NULL, N'Awal Super Market(1st Floor), 126/2, North Mugdapara', N'Mugdapara Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (127, N'1313', N'Mirpur Branch', NULL, NULL, N'zahin Plaza(1st Floor), 28-29 Mazar Road, Gabtoli', N'Mirpur Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (128, N'1321', N'Mitford Road Branch', NULL, NULL, N'Rahman Mansion (1st, 2nd Floor) 48, Mitford Road (Bangshi Bazar) Ward-67, Dhk South City Corp', N'Mitford Road Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (129, N'1339', N'Moulvibazar Branch DHK', NULL, NULL, N'66, Moulavibazar', N'Moulvibazar Branch (DHK)', NULL, 1, N'9000', N'Dhaka South Zone'),
    (130, N'1347', N'Moghbazar Branch', NULL, NULL, N'185, SHAHID SHANGBADIK SALINA PARVIN SARAK, GRAND PLAZA SHOPPING MALL, 2ND FLOOR, MOGHBAZAR,', N'Moghbazar Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (131, N'1354', N'Fulbaria Branch', NULL, NULL, N'Hannan Mansion (1st Floor), 174, Siddique Bazar', N'Fulbaria Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (132, N'1362', N'Nawabpur Branch', NULL, NULL, N'150, Nawabpur Road, Dhaka-1100', N'Nawabpur Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (133, N'1370', N'New Market Branch DHK', NULL, NULL, N'7, Mirpur Road, Nehar Bhaban (1st Floor), New Market', N'New Market Branch (DHK)', NULL, 1, N'9000', N'Dhaka South Zone'),
    (134, N'1388', N'Pallabi Branch', NULL, NULL, N'Shimanta Plaza (1st Floor),  26/D, Main Road No. 3, Sector-11, Pallabi, Mirpur', N'Pallabi Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (135, N'1396', N'Peelkhana Branch', NULL, NULL, N'Peelkhana Road, Lalbag', N'Peelkhana Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (136, N'1404', N'Posta Branch', NULL, NULL, N'90,Water Works Road,', N'Posta Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (137, N'1412', N'Ramna Branch', NULL, NULL, N'21/1, Purana Paltan, Mukti Bhaban(1st Floor)', N'Ramna Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (138, N'1420', N'Shantinagar Branch', NULL, NULL, N'40 -41, Siddeswari Circular Road, KULSUM  (1st Floor), Dhaka-1217', N'Shantinagar Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (139, N'1438', N'Satmasjid Road Branch', NULL, NULL, N'741 Satmosjid Road, Dhanmondi R/A', N'Satmasjid Road Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (140, N'1446', N'Savar Branch', NULL, NULL, N'Savar New Market (1st Floor), Dhaka Aricha Maha Sarak, Holding No.3, Savar Municipality', N'Savar Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (141, N'1453', N'North Shahjahanpur Branch', NULL, NULL, N'599, North Shahjahanpur, Dhaka-1217', N'North Shahjahanpur Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (142, N'1461', N'Eskaton Branch', NULL, NULL, N'20, New Eskaton Road, Word No.35, Dhaka North City Cor., Eastern Tower(2nd Floor), P.O and P.S. Ramna', N'Eskaton Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (143, N'1479', N'Tekerhat Branch', NULL, NULL, N'Milk Vita Road, TekerhatBazar, Union: Khalia, PS and Upazilla: Rajoir,', N'Tekerhat Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (144, N'1487', N'Tipu Sultan Road Branch', NULL, NULL, N'20,Tipu Sultan Road,Sutrapur', N'Tipu Sultan Road Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (145, N'1495', N'Naya Bazar Branch', NULL, NULL, N'13-15,Nawab Yousuf Market(1st Floor)  Naya Bazar,Dhaka-1100', N'Naya Bazar Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (146, N'1503', N'Bangla Bazar Branch', NULL, NULL, N'37, Bangla Bazar', N'Bangla Bazar Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (147, N'1511', N'Foreign Exchange Branch', NULL, NULL, N'69,Dilkhusha C/A', N'Foreign Exchange Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (148, N'1529', N'Darus Salam Road Branch', NULL, NULL, N'2, Darus Salam Road (1st Floor),  Mirpur-1', N'Darus Salam Road Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (149, N'1537', N'Kawran Bazar Branch', NULL, NULL, N'2, Jamuna Bhaban,2nd Floor, Kawran Bazar,', N'Kawran Bazar Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (150, N'1545', N'Corporate Branch', NULL, NULL, N'47, Shahid Bir Uttam Asfaqus Samad Sarak (90, Motijheel, C/A)', N'Corporate Branch', NULL, 1, N'1545', N'Corporate'),
    (151, N'1552', N'Nawabgonj Branch', NULL, NULL, N'Nawabganj', N'Nawabgonj Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (152, N'1560', N'Banijya Shakha', NULL, NULL, N'Goreb-E- Newaz Avenue, House No.34, Sector-13, Uttara', N'Banijya Shakha', NULL, 1, N'7000', N'Dhaka North Zone'),
    (153, N'1578', N'Hotel Ishakha International Branch', NULL, NULL, N'89/3, Kakrail (1st Floor), Dhaka-1000', N'Hotel Ishakha International Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (154, N'1586', N'Eastern Plaza Branch', NULL, NULL, N'Eastern Plaza(4th Floor), 70/5/48, Bir Uttam CR Dutta Sarak, Hatirpul, Dhaka-1205', N'Eastern Plaza Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (155, N'1594', N'Gulshan Branch', NULL, NULL, N'Metropoliton Shopping Plaza(1st Floor), Gulshan Circle-2', N'Gulshan Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (156, N'1602', N'Uttara Branch', NULL, NULL, N'Ahmed Plaza, Plot no. 06, Road no. 02, Sector no. 03, Uttara, Dhaka.', N'Uttara Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (157, N'1610', N'Faridpur Branch', NULL, NULL, N'Jheeltully, Faridpur-7800, Bangladesh', N'Faridpur Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (158, N'1628', N'Mohakhali Branch', NULL, NULL, N'94, Mohakhali (1st Floor)', N'Mohakhali Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (159, N'1636', N'BKSP Branch', NULL, NULL, N'FORZON PLAZA (1st FLOOR), ZIRANI BAZAR,', N'BKSP Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (160, N'1644', N'Banasree Branch', NULL, NULL, N'B.H. Nibash, Holding No.#A-22, Road No.#2, SouthBanasree, Khilgaon, Dhaka South City Corp.', N'Banasree Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (161, N'1669', N'Joydebpur Branch', NULL, NULL, N'Monju Tower (1 st floor), Autpara,Tangail Road, Chandona Chowrasta,', N'Joydebpur Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (162, N'1677', N'Tongi Branch', NULL, NULL, N'1/2, Islami market (1st Floor), Tongi Bazar, Tongi', N'Tongi Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (163, N'1685', N'Panthapath Branch', NULL, NULL, N'G. M. Complex, 150, Green Road ( 1st Floor ),  ( Green Road & Panthapath Crossing ),', N'Panthapath Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (164, N'1693', N'Badda Branch', NULL, NULL, N'Jahanara Plaza, Holding No.: F-15, Middle Badda Pragati Sarani, PO/PS: Badda', N'Badda Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (165, N'1719', N'Gopalgonj Branch', NULL, NULL, N'Ibrahim Plaza, 56/1, Batasa Patty, Gopalgonj-8100 Bangladesh', N'Gopalgonj Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (166, N'1750', N'Jamalpur Branch', NULL, NULL, N'Munir Mansion (1st Floor),  Medical Road,', N'Jamalpur Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (167, N'1800', N'Bhairab Bazar Branch', NULL, NULL, N'131 Tinpatty ( 1st Floor ), P.O.-Bhairab Bazar P.S.-Bhairab Bazar, Kishoreganj-2350', N'Bhairab Bazar Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (168, N'1826', N'Kishoregonj Branch', NULL, NULL, N'Shaha Bhaban, Holding No-567, Ward No-6, Kishoregonj pourashava, Kaporpatty, Bara Bazar,', N'Kishoregonj Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (169, N'1834', N'Bhagalpur Branch', NULL, NULL, N'Jahurul Islam Medical College & Hospital Campus,  Bhagalpur,Bajitpur, Kishoregonj-2326', N'Bhagalpur Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (170, N'1883', N'Madaripur Branch', NULL, NULL, N'Puran Bazar, Madaripur-7900', N'Madaripur Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (171, N'1925', N'Gheor Branch', NULL, NULL, N'Dr. Shajahan''s House, Chaul Patty, Gheor Bazar, Gheor, Manikgonj.', N'Gheor Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (172, N'1933', N'Manikgonj Branch', NULL, NULL, N'Karim Badal Super Market, Holding No.: 127-128 Shahid Rafique Sarak,Word No-06, Manikgonj P''shova', N'Manikganj Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (173, N'1941', N'Shibalaya Branch', NULL, NULL, N'Razzak Plaza, Tepra Bazar, Shibalaya,', N'Shibalaya Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (174, N'1958', N'Nabagram Branch', NULL, NULL, N'Vill. & P.O.: Nabagram P.S.: Manikganj', N'Nabagram Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (175, N'1966', N'Konabari Branch', NULL, NULL, N'Noor Mansion (1st Floor), Dhaka-Tangail Road, Konabari', N'Konabari Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (176, N'2006', N'Munshiganj Branch', NULL, NULL, N'Munshiganj Plaza(1st Floor), Old Kachari Road', N'Munshiganj Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (177, N'2014', N'Rekabi Bazar Branch', NULL, NULL, N'Abdul Ali Super Market Union and P.O. Panchashar', N'Rekabi Bazar Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (178, N'2063', N'Mymensingh Branch', NULL, NULL, N'41/A, Chota Bazar(1st Floor)', N'Mymensingh Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (179, N'2071', N'Haluaghat Branch', NULL, NULL, N'Uttar Bazar , Haluaghat Mymensingh', N'Haluaghat Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (180, N'2113', N'Sonargaon Branch', NULL, NULL, N'P.O.-Bara Nagar,Sonargaon, Narayanganj-1400', N'Sonargaon Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (181, N'2139', N'Bhulta Branch', NULL, NULL, N'Rupganj, Bhulta, Narayanganj', N'Bhulta Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (182, N'2147', N'D.I.T Branch', NULL, NULL, N'Wali Super Market,73/1, B. B.  Road,Narayanganj-1400', N'D.I.T Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (183, N'2154', N'Narayanganj Branch', NULL, NULL, N'Uttara Bank Bhaban 131/34, Bangabandhu Road', N'Narayanganj Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (184, N'2162', N'Netaiganj Branch', NULL, NULL, N'214, B.K. Road, Netaiganj, Narayanganj', N'Netaiganj Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (185, N'2170', N'Tan Bazar Branch', NULL, NULL, N'16.2,S.M.Maleh Road ,Tan Bazar Narayangonj-1400', N'Tan Bazar Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (186, N'2212', N'Ghorasal Branch', NULL, NULL, N'Ghorasal Bazar, PO-Ghorasal,PS-Palash', N'Ghorasal Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (187, N'2220', N'Narsingdi Branch', NULL, NULL, N'Shashi Plaza (1st Floor), 138, C & B Road', N'Narsingdi Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (188, N'2238', N'Sarkarkhana Branch', NULL, NULL, N'Ghorasal, P.O. Sarkarkhana,  P.S. Palash, District: Narsingdi-1611', N'Sarkarkhana Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (189, N'2246', N'Madhabdi Bazar Branch', NULL, NULL, N'P.O.: Madhabdi Bazar', N'Madhabdi Bazar Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (190, N'2287', N'Netrokona Branch', NULL, NULL, N'Bhuiyan Plaza (1st Floor), Bara Bazar, Netrokona Paurashava', N'Netrokona Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (191, N'2303', N'Rajbari Branch', NULL, NULL, N'Main road, Rajbari', N'Rajbari Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (192, N'2352', N'Shariatpur Branch', NULL, NULL, N'Spain Plaza (1st Floor), Palong Bazar,  Shariatpur-8000', N'Shariatpur Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (193, N'2402', N'Sherpur Branch', NULL, NULL, N'SHAHID BULBUL SARAK, MUNSHI BAZAAR, SHERPUR TOWN, SHERPUR SADAR,', N'Sherpur Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (194, N'2451', N'Atia Branch', NULL, NULL, N'Vill-Silimpur, Dag No. SA-206, BS-167, Khatian No . SA-127, BS-157, Mouza-Pirojpur,  PS-Delduar', N'Atia Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (195, N'2469', N'Tangail Branch', NULL, NULL, N'Kanak Super Market (1st Floor),  Old Adalat Road,Tangail-1900', N'Tangail Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (196, N'2519', N'Bagerhat Branch', NULL, NULL, N'Holding No.-158, Main Road, Word No. #5, Bagerhat Pourashava, P.S: Bagerhat.', N'Bagerhat Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (197, N'2527', N'Mongla Branch', NULL, NULL, N'54/1, 1st Floor, Main Road Mongla Port, Mongla', N'Mongla Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (198, N'2550', N'Barguna Branch', NULL, NULL, N'Advocate Ansar Plaza (1st Floor), Nazrul Islam Road, Barguna-8700, Bangladesh', N'Barguna Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (199, N'2600', N'Barishal Branch', NULL, NULL, N'Aryya Laxmi Bhaban, 99,Sadar Road, Barishal-8200, Bangladesh', N'Barishal Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (200, N'2618', N'Chawk Bazar BAR Branch', NULL, NULL, N'Jonaki Shopping Complex (1st Floor), 79,Chawk Bazar, Ward No:9', N'Chawk Bazar (BAR) Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (201, N'2667', N'Bhola Branch', NULL, NULL, N'K. Jahan Shopping Complex, Sadar Road', N'Bhola Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (202, N'2675', N'Daulatkhan Branch', NULL, NULL, N'Daulatkhan Bazar, Bhola-8310, Bangladesh', N'Daulatkhan Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (203, N'2683', N'Lalmohon Branch', NULL, NULL, N'Mia Plaza, Holding No. 878 & 879, Ward No 6,  Sadar Road, Lalmohon Poursava, P.S : Lalmohon', N'Lalmohan Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (204, N'2691', N'Tajumuddin Branch', NULL, NULL, N'Ahmed Bhaban (1st Floor), Hat Shashigonj Bazar,  Tazumuddin,', N'Tajumuddin Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (205, N'2758', N'Chuadanga Branch', NULL, NULL, N'Anowar Tower, Ferry Ghat Road Chuadanga-7200', N'Chuadanga Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (206, N'2808', N'Jashore Branch', NULL, NULL, N'Municipal Road, Near Chowrasta, Jashore-7400', N'Jashore Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (207, N'2816', N'Noapara Branch', NULL, NULL, N'Noapara Bazar, Noapara,  Avoy Nagar, Jessore-7460', N'Noapara Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (208, N'2857', N'Jhalokathi Branch', NULL, NULL, N'30, Kapuria Patty, Jhalakati-8400', N'Jhalakati Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (209, N'2907', N'Jhenaidah Branch', NULL, NULL, N'Sher-e-Bangla Road,Jhenaidah, Jhenaidah-7300', N'Jhenaidah Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (210, N'2956', N'Daulatpur Branch', NULL, NULL, N'Upper Jeshore Road, Daulatpur', N'Daulatpur Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (211, N'2964', N'Khalishpur Branch', NULL, NULL, N'343,Liberty Super Market, BIDC Road, Khalishpur,', N'Khalishpur Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (212, N'2972', N'Lower Jashore Road Branch', NULL, NULL, N'Lower Jashore Road, Khulna-9100', N'Lower Jashore Road Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (213, N'2980', N'Sir Iqbal Road Branch', NULL, NULL, N'2/A, Sir Ikbal Road', N'Sir Iqbal Road Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (214, N'2998', N'K.D.A Branch', NULL, NULL, N'12, K.D.A. Commercial Area', N'K.D.A Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (215, N'3020', N'Kushtia Branch', NULL, NULL, N'First Floor, H# 1258, 27 N.S.Road,  Ward# 2, Kushtia Pourashava,', N'Kushtia Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (216, N'3053', N'Magura Branch', NULL, NULL, N'M.R. Road (College Road)', N'Magura Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (217, N'3103', N'Meherpur Branch', NULL, NULL, N'Main Road, 336/2 Hotel Bazar ( 1st Floor ),  P.O. & P.S. - Meherpur, Meherpur-7100', N'Meherpur Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (218, N'3152', N'Narail Branch', NULL, NULL, N'Rupganj Bazar, Ratanganj', N'Narail Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (219, N'3202', N'Galachipa Branch', NULL, NULL, N'Galachipa, Patuakhali-8640, Bangladesh', N'Galachipa Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (220, N'3210', N'Khepupara Branch', NULL, NULL, N'M.M Plaza, Notun Bazar Road,  Kalapara', N'Khepupara Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (221, N'3228', N'Patuakhali Branch', NULL, NULL, N'Madina Jame Masjid Market (1st Floor),  P.O. Road Terminal Ghat, Patuakhali', N'Patuakhali Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (222, N'3277', N'Mathbaria Branch', NULL, NULL, N'Aziz Super Market (1st Floor), Pharmacy Road P.O. & P.S.: Mathbaria', N'Mathbaria Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (223, N'3285', N'Pirojpur Branch', NULL, NULL, N'AYSHA PLAZA, 390,390/1, POST OFFICE ROAD,', N'Pirojpur Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (224, N'3338', N'Satkhira Branch', NULL, NULL, N'Sardar Shoping Complex ( 1st Floor ),   Abul Kashem Road, Old Bus Stand, Satkhira-9400', N'Satkhira Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (225, N'3368', N'Bogura Branch', NULL, NULL, N'Habib Mansion (1st floor), Kabi Nazrul Islam Road ,Bogura-5800', N'Bogura Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (226, N'3418', N'Phulbari Branch', NULL, NULL, N'Holding No-148, Sadar Road, Ward No-5, Phulbari Pourasava', N'Phulbari Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (227, N'3426', N'Pulhat Branch', NULL, NULL, N'Pulhat Bazar,Kotwali, Dinajpur-5200', N'Pulhat Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (228, N'3434', N'Dinajpur Branch', NULL, NULL, N'Mokbul Mansion (1st Floor), Maldahpatty,', N'Dinajpur Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (229, N'3442', N'Station Road Branch', NULL, NULL, N'Abdur Rahim Super Market, Station Road,Dinajpur-5200', N'Station Road Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (230, N'3509', N'Gaibandha Branch', NULL, NULL, N'Park Road, Gaibandha-5700', N'Gaibandha Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (231, N'3558', N'Joypurhat Branch', NULL, NULL, N'Sarwardi Market, Sadar Road', N'Joypurhat Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (232, N'3608', N'Kurigram Branch', NULL, NULL, N'N.R Plaza,Bazar Road Kurigram-5600', N'Kurigram Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (233, N'3657', N'Lalmonirhat Branch', NULL, NULL, N'Goshala Road, Ward No - 3, Holding No. -07/935, Lalmonirhat-5500', N'Lalmonirhat Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (234, N'3707', N'Bonpara Branch', NULL, NULL, N'P.O: Haroa, P.S: Baraigram', N'Bonpara Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (235, N'3715', N'Lalpur Branch', NULL, NULL, N'Kafiluddin Market ( 1st Floor ), Trimohini More,  P.O.-Lalpur, P.S. Lalpur, Natore,', N'Lalpur Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (236, N'3723', N'Natore Branch', NULL, NULL, N'P.O.: Kanaikhali', N'Natore Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (237, N'3772', N'Naogaon Branch', NULL, NULL, N'Mofizuddin Market, Main Road', N'Naogaon Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (238, N'3814', N'Chapainawabgonj Branch', NULL, NULL, N'P.O: Chapainawbganj, Dist: Chapainawabgonj', N'Chapainawabgonj Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (239, N'3822', N'Kansat Branch', NULL, NULL, N'P.O.: Kansat, P.S.: Shibganj', N'Kansat Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (240, N'3855', N'Nilphamari Branch', NULL, NULL, N'Poura Market, Nilphamary-5300', N'Nilphamari Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (241, N'3905', N'Ishwardi Branch', NULL, NULL, N'Rashid Mansion (1st Floor) Isurdi Main Road,P.O.-Isurdi, Pabna', N'Ishwardi Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (242, N'3913', N'Pabna Branch', NULL, NULL, N'Sonapatty, P.O.-Pabna', N'Pabna Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (243, N'3970', N'Puthia Branch', NULL, NULL, N'Raihan Clinik, P.O.: Puthia', N'Puthia Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (244, N'3988', N'Mahisalbari Branch', NULL, NULL, N'P.O.: Mahisal Bari, P.S.: Godagari', N'Mahisalbari Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (245, N'4002', N'New Market Branch Rajshahi', NULL, NULL, N'Gaushia Market, Sultanabad , P.O: Ghoramara,  P.S : Boalia, Dist : Rajshahi-6100', N'New Market Branch (Rajshahi)', NULL, 1, N'1400', N'Rajshahi Zone'),
    (246, N'4010', N'Shaheb Bazar Branch', NULL, NULL, N'H-75, W#-12, Al-Hasib Plaza (1st Floor), Shaheb Bazar, Ganak Para, Ghoramara, Boalia', N'Shaheb Bazar Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (247, N'4028', N'Rani Bazar Branch', NULL, NULL, N'P.O.: Ghoramara, P.S.: Boalia', N'Rani Bazar Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (248, N'4069', N'Poura Park Market Branch', NULL, NULL, N'Poura Park Market (1st Floor),  Station Road,Rangpur-5400', N'Poura Park Market Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (249, N'4077', N'Saidpur Branch', NULL, NULL, N'41-42, Khaled Market (1st floor), Shahid Dr. Zikrul Haque Road, Saidpur,', N'Saidpur Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (250, N'4085', N'Rangpur Branch', NULL, NULL, N'Dewanbari Road, Lohapotti', N'Rangpur Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (251, N'4119', N'Sirajgonj Branch', NULL, NULL, N'210, S.S. Road, Babu Plaza', N'Sirajgonj Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (252, N'4127', N'Subgacha Branch', NULL, NULL, N'R.M Super Market (1st Floor), Alampur Chowrasta,  Kazipur Pourashava, Kazipur,', N'Subgacha Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (253, N'4135', N'Ullapara Branch', NULL, NULL, N'Selim Plaza (1st Floor), Thana Road, Ullapara', N'Ullapara Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (254, N'4150', N'Thakurgaon Branch', NULL, NULL, N'Mouchak Super Market, 162, New Circular Road,', N'Thakurgaon Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (255, N'4168', N'Shahjadpur Branch', NULL, NULL, N'Municipal Holding No.: 357 (1st Floor), Mouza-Dariapur, P.O/P.S.: Shahajadpur', N'Shahjadpur Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (256, N'4169', N'Gazipura Branch', NULL, NULL, N'Umme Solaiman Garden, 70/ Dhaka  Mymensingh Highway Road, Tongi, Gazipur', N'Gazipura Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (257, N'005901', N'Elliotganj Bazar Sub Branch', NULL, NULL, N'Munshi Mir Kashem Super Market-2 (1st floor), Elliotganj Bazar, Mubarakpur, Union 19, Daudkandi, Cumilla', N'Elliotganj Bazar Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (258, N'006701', N'Puran Bazar Sub Branch', NULL, NULL, N'Ibrahim Mansion (1st Floor), Holding 724, Ward 1, Goalpatti Road, Chandpur', N'Puran Bazar Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (259, N'006702', N'Hajiganj Sub Branch', NULL, NULL, N'Hajigonj Tower (1st Floor), Holding 793, Hajigonj Bazar Road, Chandpur', N'Hajigonj Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (260, N'008301', N'Pahartali Sub Branch', NULL, NULL, N'Yakub Tower (2nd floor), 940/A, D T Road, Pahartali Bazar, Pahartali, Chattogram', N'Pahartali Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (261, N'011701', N'Raozan Sub Branch', NULL, NULL, N'Anjuma Square (1st Floor) Holding- PH-47, Shah Latif Road, Ward-8, Roazan Pourashava, PS-Raozan, Chattogram', N'Raozan Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (262, N'011702', N'Hathazari Sub Branch', NULL, NULL, N'A K (1st Floor), Holding 25, Ramgarh Road, Hathazari, Chattogram', N'Hathazari Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (263, N'024001', N'Shiberhat Sub Branch', NULL, NULL, N'Maa Plaza (1st Floor), 15 Maitbhangha, Swandip, Chattogram', N'Shiber Hat Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (264, N'024002', N'Akbar Hat Sub Branch', NULL, NULL, N'Babul Market (1st floor), Akbarhat, 19 Amanullah Union, Swandip, Chattogram', N'Akbar Hat Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (265, N'028101', N'Ranirhat Sub Branch', NULL, NULL, N'Amena Super Market, Ranirhat, Modyyaghagra, Rajanagar, Rangunia, Chattogram', N'Ranirhat Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (266, N'028102', N'Mainimukh Bazar Sub Branch', NULL, NULL, N'Satata Market (1st floor), Vill- Mainimukh Bazar, Union- 6 No. Mainimukh Union, PS- Langadu, Dist- Rangamati', N'Mainimukh Bazar Sub Branch', NULL, 1, N'1600', N'Chattogram Zone'),
    (267, N'031501', N'Paduar Bazar Sub Branch', NULL, NULL, N'Abdur Rahman Super Marker (1st floor), Srimantapur Laksham Road, Cumilla', N'Paduar Bazar Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (268, N'047101', N'Baniachong Sub Branch', NULL, NULL, N'Mokka Tower (1st floor), Baniachong, Sagardighi, Habiganj', N'Baniachong Sub Branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (269, N'057001', N'Shamshernagar Sub Branch', NULL, NULL, N'S. S. R Plaza (1st Floor), Vill-Shamshernagar, PS-Kamolganj, Moulvibazar', N'Shamshernagar Sub branch', NULL, 1, N'1100', N'Sylhet Zone'),
    (270, N'063801', N'Dilder Market Sub Branch', NULL, NULL, N'Golden Plaza (1st Floor), Dilder Market, Kabilpur, Senbag, Noakhali', N'Dilder Market Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (271, N'067901', N'Hatiya Bazar Sub Branch', NULL, NULL, N'Ishita Tower (1st Floor), Kajirtek, 75 Boyarchar, Harni, Hatiya, Noakhali', N'Hatiya Bazar Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (272, N'069501', N'Chaprashirhat Sub Branch', NULL, NULL, N'Post Office: Chaprashirhat Thana: Kabirhat Chaprashirhat Noakhali', N'Chaprashirhat Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (273, N'069502', N'Daganbhuiyan Sub Branch', NULL, NULL, N'Bulu Shopping Complex, Laxmipur, Daganbhuiyan, Feni', N'Daganbhuiyan Sub Branch', NULL, 1, N'1000', N'Cumilla Zone'),
    (274, N'115601', N'Kaliakair Sub Branch', NULL, NULL, N'488, Akota Shopping Complex (2nd Floor), Kaliakair Bazar Road, Gazipur', N'Kaliakair Sub Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (275, N'140401', N'Kamrangirchar Sub Branch', NULL, NULL, N'Shah Jahan Market (1st floor), Holding 126, Aminbagh, Chand Masjid Road, Ward 56, Kamrangirchar, Dhaka', N'Kamrangirchar Sub Branch', NULL, 1, N'9000', N'Dhaka South Zone'),
    (276, N'161001', N'Nagarkanda Sub Branch', NULL, NULL, N'Rahman Plaza (1st floor), Machh Bazar Goli, Nagarkanda, Faridpur', N'Nagarkanda Sub Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (277, N'169301', N'Basundhara Sub Branch', NULL, NULL, N'Syed Ali Super Amrket (1st floor), Ka-11/2/D, Basundhara Road, Vatara, Dhaka', N'Bashundhara Sub Branch', NULL, 1, N'5000', N'Dhaka Central Zone'),
    (278, N'180001', N'Ashuganj Sub Branch', NULL, NULL, N'Four Star Plaza, Chal Bazar, Sonarampurr, Ashuganj, Brahmanbaria', N'Bhairab Bazar Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (279, N'183401', N'Kuliarchar Sub Branch', NULL, NULL, N'Lal Chan Chairman  Super Market (1st floor), Holding No-2340, Station Road, Ward No-03, Kishorgonj', N'Kuliarchar Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (280, N'193301', N'Saturia Sub Branch', NULL, NULL, N'Marzina Bhaban (1st floor), Kaonnara, Saturia Bazar, Manikgonj', N'Saturia Sub Branch', NULL, 1, N'7000', N'Dhaka North Zone'),
    (281, N'206301', N'Trishal Sub Branch', NULL, NULL, N'Aftab Mension, Gohatta Moor, Porabari Road, Trishal, Mymensngh', N'Trishal Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (282, N'206302', N'Ishwarganj Sub Branch', NULL, NULL, N'Bocha Babu Complex (1st Floor), Holding-0185-00, Main Road, Ward No-1, Ishwarganj Pourashava, PS- Ishwarganj, Mymensingh', N'Ishwarganj Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (283, N'206303', N'Muktagacha Sub Branch', NULL, NULL, N'702, Moharaza Road, Mukatagacha-2210, Mymensingh', N'Muktagacha Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (284, N'211301', N'Madanpur Sub Branch', NULL, NULL, N'Anas Bhaban (1st floor), 22, Narayangonj City Corporation, Bander, Narayangonj', N'Madanpur Sub Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (285, N'222001', N'Belabo Sub Branch', NULL, NULL, N'Abbas Ali Market, Belabo Bazar, Belabo, Narsingdi', N'Belabo Sub Branch', NULL, 1, N'8000', N'Narayanganj Zone'),
    (286, N'228701', N'Kalmakanda Sub Branch', NULL, NULL, N'Chandan Plaza (1st floor), Kalmakanda Bazar, Netrokona', N'Kalmakanda Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (287, N'228702', N'Durgapur Sub Branch', NULL, NULL, N'218, Suborna Plaza (1st Floor), Moddhobazar Main Road, Durgapur, Netrokona', N'Durgapur Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (288, N'246901', N'Madhupur Sub Branch', NULL, NULL, N'BR Complex Bhaban (1st floor), 1528/4, Mymensingh Road, Madhupur, Tangail', N'Madhupur Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (289, N'246902', N'Elenga Sub Branch', NULL, NULL, N'Mannan sikder Plaza (1st floor), Bazar Road, Elenga, Kalihati, Tangail', N'Elenga Sub Branch', NULL, 1, N'6000', N'Mymensingh Zone'),
    (290, N'260001', N'Moshang Bazar Sub Branch', NULL, NULL, N'Moshang, 4 No Otra, Wazirpur, Barishal', N'Moshang Bazar Sub Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (291, N'269101', N'Kunjerhat Sub Branch', NULL, NULL, N'Nayon Plaza (1st Floor), Kunjerhat Bazar, Borhanuddin, Bhola', N'Kunjerhat Sub Branch', NULL, 1, N'1300', N'Barishal Zone'),
    (292, N'275801', N'Jibannagar Sub Branch', NULL, NULL, N'Iva Tower (1st floor), Changkhali Road, Jibannagar, Chuadanga', N'Jibannagar Sub Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (293, N'280801', N'Navaran Sub Branch', NULL, NULL, N'Khan Mahal (1st floor), Navaran, Burujbagan, Sharsha, Jashore', N'Navaran Sub Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (294, N'280802', N'Keshabpur Sub Branch', NULL, NULL, N'Holding No-1699 (1st floor), Main Road, Ward No-04, Keshabpur Pourashava, PS- Keshabpur, Dist- Jashore', N'Keshabpur Sub Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (295, N'290701', N'Kaligonj Sub Branch', NULL, NULL, N'Belayat Mansion (1st floor), Modhuganj Sarok, Ward No. 05, Kaligonj Pourashava, PS- Kaliganj, Dist- Jhenaidah', N'Kaliganj Sub Branch', NULL, 1, N'1200', N'Khulna Zone'),
    (296, N'302001', N'Poradaha Sub Branch', NULL, NULL, N'Katdah, Poradaha, Mirpur, Kushtia', N'Poradaha Sub Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (297, N'336801', N'Sherpur Sub Branch', NULL, NULL, N'Rubi Complex (1st Floor) Holding No-4049, Dhaka-Sherpur Road, Ward No-07, Sherpur Pourashava, PS-Sherpur, Bogura', N'Sherpur Sub Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (298, N'341801', N'Birampur Sub Branch', NULL, NULL, N'Jharna Super Shopping Complex (1st Floor), Holding-063400, Dinajpur-Dhaka Highway Road, Ward-05, Birampur Pourashava, PS- Birampur, Dist- Dinajpur', N'Birampur Sub Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (299, N'343401', N'Birganj Sub Branch', NULL, NULL, N'Owahed Plaza (1st Floor), Holding 81, Khansama Road, Birganj, Dinajpur', N'Birganj Sub Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (300, N'350901', N'Dhaperhat Sub Branch', NULL, NULL, N'Palanpara, 6 Dhaperhat Union, Sadullapur, Gaibandha', N'Dhaperhat Sub Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (301, N'371501', N'Bagha Sub Branch', NULL, NULL, N'Niyat Ali Super Market,H# 0439, Bagha, Rajshahi', N'Bagha Sub Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (302, N'377201', N'Nazipur Sub Branch', NULL, NULL, N'Uttara Plaza (1st floor), 865, Dhamurhat Road, Potnitola, Noagaon', N'Nazipur Sub Branch', NULL, 1, N'1500', N'Bogura Zone'),
    (303, N'391301', N'Ataikula Sub Branch', NULL, NULL, N'Abdul Aziz Super Market, 1st Floor, Ataikula Bazar, Raghunathpur, Pabna-6601', N'Ataikula Sub Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (304, N'391302', N'Sujanagar Sub Branch', NULL, NULL, N'Raja-Badsha Complex (1st floor), Holding No-323/03, Ward No-03, Sujanagar, Pabna', N'Sujanagar Sub Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (305, N'391303', N'Atghoria Sub Branch', NULL, NULL, N'367/382, Al Helal Super Market (1st floor), Chatmohor Road, Atghoria, Pabna', N'Atghoria Sub Branch', NULL, 1, N'1400', N'Rajshahi Zone'),
    (306, N'1300', N'Barishal Zone', NULL, NULL, N'', N'Barishal Zone', NULL, 1, N'3', N'1180'),
    (307, N'1500', N'Bogura Zone', NULL, NULL, N'', N'Bogura Zone', NULL, 1, N'27', N'1180'),
    (308, N'1600', N'Chattogram Zone', NULL, NULL, N'', N'Chattogram Zone', NULL, 1, N'57', N'1180'),
    (309, N'1000', N'Cumilla Zone', NULL, NULL, N'', N'Cumilla Zone', NULL, 1, N'99', N'1180'),
    (310, N'5000', N'Dhaka Central Zone', NULL, NULL, N'', N'Dhaka Central Zone', NULL, 1, N'124', N'1180'),
    (311, N'7000', N'Dhaka North Zone', NULL, NULL, N'', N'Dhaka North Zone', NULL, 1, N'152', N'1180'),
    (312, N'9000', N'Dhaka South Zone', NULL, NULL, N'', N'Dhaka South Zone', NULL, 1, N'177', N'1180'),
    (313, N'1200', N'Khulna Zone', NULL, NULL, N'', N'Khulna Zone', NULL, 1, N'210', N'1180'),
    (314, N'0037', N'Mymensingh Zone', NULL, NULL, N'', N'Ashuganj Branch', NULL, 1, N'222', N'6000'),
    (315, N'6000', N'Mymensingh Zone', NULL, NULL, N'', N'Mymensingh Zone', NULL, 1, N'242', N'1180'),
    (316, N'8000', N'Narayanganj Zone', NULL, NULL, N'', N'Narayanganj Zone', NULL, 1, N'257', N'1180'),
    (317, N'1400', N'Rajshahi Zone', NULL, NULL, N'', N'Rajshahi Zone', NULL, 1, N'284', N'1180'),
    (318, N'1100', N'Sylhet Zone', NULL, NULL, N'', N'Sylhet Zone', NULL, 1, N'314', N'1100')
;

-- Merge temp branches into dbo.branches (Update existing or insert new)
UPDATE b
SET b.zone_id = t.zone_id,
    b.zone_name = t.zone_name,
    b.routing_number = COALESCE(t.routing_number, b.routing_number),
    b.district = COALESCE(t.district, b.district),
    b.phone = COALESCE(t.phone, b.phone),
    b.email = COALESCE(t.email, b.email),
    b.address = CASE WHEN b.address IS NULL OR b.address = '' THEN t.address ELSE b.address END
FROM dbo.branches b
INNER JOIN #temp_branches t ON b.branch_code = t.branch_code;

SET IDENTITY_INSERT dbo.branches ON;

INSERT INTO dbo.branches (id, branch_code, branch_name, routing_number, district, address, phone, email, status, zone_id, zone_name)
SELECT t.id, t.branch_code, t.branch_name, t.routing_number, t.district, t.address, t.phone, t.email, t.status, t.zone_id, t.zone_name
FROM #temp_branches t
WHERE NOT EXISTS (SELECT 1 FROM dbo.branches b WHERE b.branch_code = t.branch_code OR b.id = t.id);

SET IDENTITY_INSERT dbo.branches OFF;

DROP TABLE #temp_branches;

-- 5. SEED ZONE MANAGEMENT PERMISSIONS
IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'ZONE_VIEW')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('ZONE_VIEW', 'View Zones', 'Zone Management', 'VIEW', 'View administrative zones list and details');

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'ZONE_CREATE')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('ZONE_CREATE', 'Create Zone', 'Zone Management', 'CREATE', 'Create new administrative zone');

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'ZONE_EDIT')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('ZONE_EDIT', 'Edit Zone', 'Zone Management', 'EDIT', 'Edit zone details and toggle status');

IF NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE permission_code = 'ZONE_DELETE')
    INSERT INTO dbo.permissions (permission_code, permission_name, module_name, action_type, description)
    VALUES ('ZONE_DELETE', 'Delete Zone', 'Zone Management', 'DELETE', 'Delete unassigned administrative zone');

-- Assign ZONE permissions to ADMIN, SUPER_ADMIN, POS_ADMIN roles
INSERT INTO dbo.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM dbo.roles r, dbo.permissions p
WHERE p.permission_code IN ('ZONE_VIEW', 'ZONE_CREATE', 'ZONE_EDIT', 'ZONE_DELETE')
  AND (UPPER(r.role_name) LIKE '%ADMIN%')
  AND NOT EXISTS (
      SELECT 1 FROM dbo.role_permissions rp 
      WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
