-- 1. Fix Zone 1180 name to Head Office
UPDATE zones SET zone_name = 'Head Office', description = 'Uttara Bank Head Office / Central Control' WHERE zone_code = '1180';
UPDATE zones SET description = 'Rajshahi Regional Zone' WHERE zone_code = '1400';

-- 2. Re-point test applications and requisitions to real branch codes

DECLARE @realGulshanId INT = (SELECT TOP 1 id FROM branches WHERE branch_code = '1594');
DECLARE @realUttaraId INT = (SELECT TOP 1 id FROM branches WHERE branch_code = '1602');
DECLARE @realSatmasjidId INT = (SELECT TOP 1 id FROM branches WHERE branch_code = '1438');

UPDATE bqr_applications SET branch_id = @realGulshanId WHERE branch_id IN (SELECT id FROM branches WHERE branch_code = '1311');
UPDATE bqr_applications SET branch_id = @realUttaraId WHERE branch_id IN (SELECT id FROM branches WHERE branch_code = '1315');
UPDATE bqr_applications SET branch_id = @realSatmasjidId WHERE branch_id IN (SELECT id FROM branches WHERE branch_code = '1325');

UPDATE roll_paper_requisitions SET branch_id = @realGulshanId WHERE branch_id IN (SELECT id FROM branches WHERE branch_code = '1311');


-- 3. Delete obsolete mock dummy branches (IDs 3 to 40)
DELETE FROM branches WHERE branch_code IN ('1311', '1315', '1320', '1325', '1330', '1335', '1340', '1345', '1350', '1355', '1360', '1365', '2101', '2105', '2110', '2115', '2120', '2125', '2130', '2135', '2140', '2145', '2150', '3101', '3105', '3110', '3115', '3120', '4101', '4105', '4110', '5101', '5105', '5110', '6101', '7101', '7105', '8101');

-- 4. Upsert/Update all 314 authoritative branches from BRANCH_HOME_BANK
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2550')
BEGIN
    UPDATE branches 
    SET branch_name = 'Barguna Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Advocate Ansar Plaza (1st Floor), Nazrul Islam Road, Barguna-8700, Bangladesh', 
        status = 1 
    WHERE branch_code = '2550';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2550', 'Barguna Branch', 'Advocate Ansar Plaza (1st Floor), Nazrul Islam Road, Barguna-8700, Bangladesh', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2600')
BEGIN
    UPDATE branches 
    SET branch_name = 'Barishal Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Aryya Laxmi Bhaban, 99,Sadar Road, Barishal-8200, Bangladesh', 
        status = 1 
    WHERE branch_code = '2600';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2600', 'Barishal Branch', 'Aryya Laxmi Bhaban, 99,Sadar Road, Barishal-8200, Bangladesh', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1300')
BEGIN
    UPDATE branches 
    SET branch_name = 'Barishal Zone', 
        zone_id = '1180', 
        zone_name = 'Barishal Zone', 
        address = 'Aryya Laxmi Bhaban, 99, Sadar Road, Barishal-8200', 
        status = 1 
    WHERE branch_code = '1300';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1300', 'Barishal Zone', 'Aryya Laxmi Bhaban, 99, Sadar Road, Barishal-8200', '1180', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2667')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bhola Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'K. Jahan Shopping Complex, Sadar Road', 
        status = 1 
    WHERE branch_code = '2667';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2667', 'Bhola Branch', 'K. Jahan Shopping Complex, Sadar Road', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0409')
BEGIN
    UPDATE branches 
    SET branch_name = 'Charfashion Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Thana Road, Charfashion Pourashava, Holding No.145 Word No. 04, P.S. Charfashion, P.O. Charfashion', 
        status = 1 
    WHERE branch_code = '0409';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0409', 'Charfashion Branch', 'Thana Road, Charfashion Pourashava, Holding No.145 Word No. 04, P.S. Charfashion, P.O. Charfashion', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2618')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chawk Bazar (BAR) Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Jonaki Shopping Complex (1st Floor), 79,Chawk Bazar, Ward No:9', 
        status = 1 
    WHERE branch_code = '2618';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2618', 'Chawk Bazar (BAR) Branch', 'Jonaki Shopping Complex (1st Floor), 79,Chawk Bazar, Ward No:9', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2675')
BEGIN
    UPDATE branches 
    SET branch_name = 'Daulatkhan Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Daulatkhan Bazar, Bhola-8310, Bangladesh', 
        status = 1 
    WHERE branch_code = '2675';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2675', 'Daulatkhan Branch', 'Daulatkhan Bazar, Bhola-8310, Bangladesh', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1610')
BEGIN
    UPDATE branches 
    SET branch_name = 'Faridpur Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Jheeltully, Faridpur-7800, Bangladesh', 
        status = 1 
    WHERE branch_code = '1610';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1610', 'Faridpur Branch', 'Jheeltully, Faridpur-7800, Bangladesh', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3202')
BEGIN
    UPDATE branches 
    SET branch_name = 'Galachipa Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Galachipa, Patuakhali-8640, Bangladesh', 
        status = 1 
    WHERE branch_code = '3202';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3202', 'Galachipa Branch', 'Galachipa, Patuakhali-8640, Bangladesh', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2857')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jhalakati Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = '30, Kapuria Patty, Jhalakati-8400', 
        status = 1 
    WHERE branch_code = '2857';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2857', 'Jhalakati Branch', '30, Kapuria Patty, Jhalakati-8400', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3210')
BEGIN
    UPDATE branches 
    SET branch_name = 'Khepupara Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'M.M Plaza, Notun Bazar Road,  Kalapara', 
        status = 1 
    WHERE branch_code = '3210';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3210', 'Khepupara Branch', 'M.M Plaza, Notun Bazar Road,  Kalapara', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '269101')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kunjerhat Sub Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Nayon Plaza (1st Floor), Kunjerhat Bazar, Borhanuddin, Bhola', 
        status = 1 
    WHERE branch_code = '269101';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('269101', 'Kunjerhat Sub Branch', 'Nayon Plaza (1st Floor), Kunjerhat Bazar, Borhanuddin, Bhola', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2683')
BEGIN
    UPDATE branches 
    SET branch_name = 'Lalmohan Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Mia Plaza, Holding No. 878 & 879, Ward No 6,  Sadar Road, Lalmohon Poursava, P.S : Lalmohon', 
        status = 1 
    WHERE branch_code = '2683';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2683', 'Lalmohan Branch', 'Mia Plaza, Holding No. 878 & 879, Ward No 6,  Sadar Road, Lalmohon Poursava, P.S : Lalmohon', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1883')
BEGIN
    UPDATE branches 
    SET branch_name = 'Madaripur Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Puran Bazar, Madaripur-7900', 
        status = 1 
    WHERE branch_code = '1883';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1883', 'Madaripur Branch', 'Puran Bazar, Madaripur-7900', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3277')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mathbaria Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Aziz Super Market (1st Floor), Pharmacy Road P.O. & P.S.: Mathbaria', 
        status = 1 
    WHERE branch_code = '3277';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3277', 'Mathbaria Branch', 'Aziz Super Market (1st Floor), Pharmacy Road P.O. & P.S.: Mathbaria', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '260001')
BEGIN
    UPDATE branches 
    SET branch_name = 'Moshang Bazar Sub Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Moshang, 4 No Otra, Wazirpur, Barishal', 
        status = 1 
    WHERE branch_code = '260001';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('260001', 'Moshang Bazar Sub Branch', 'Moshang, 4 No Otra, Wazirpur, Barishal', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '161001')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nagarkanda Sub Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Rahman Plaza (1st floor), Machh Bazar Goli, Nagarkanda, Faridpur', 
        status = 1 
    WHERE branch_code = '161001';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('161001', 'Nagarkanda Sub Branch', 'Rahman Plaza (1st floor), Machh Bazar Goli, Nagarkanda, Faridpur', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3228')
BEGIN
    UPDATE branches 
    SET branch_name = 'Patuakhali Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Madina Jame Masjid Market (1st Floor),  P.O. Road Terminal Ghat, Patuakhali', 
        status = 1 
    WHERE branch_code = '3228';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3228', 'Patuakhali Branch', 'Madina Jame Masjid Market (1st Floor),  P.O. Road Terminal Ghat, Patuakhali', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3285')
BEGIN
    UPDATE branches 
    SET branch_name = 'Pirojpur Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'AYSHA PLAZA, 390,390/1, POST OFFICE ROAD,', 
        status = 1 
    WHERE branch_code = '3285';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3285', 'Pirojpur Branch', 'AYSHA PLAZA, 390,390/1, POST OFFICE ROAD,', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2303')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rajbari Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Main road, Rajbari', 
        status = 1 
    WHERE branch_code = '2303';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2303', 'Rajbari Branch', 'Main road, Rajbari', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2352')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shariatpur Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Spain Plaza (1st Floor), Palong Bazar,  Shariatpur-8000', 
        status = 1 
    WHERE branch_code = '2352';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2352', 'Shariatpur Branch', 'Spain Plaza (1st Floor), Palong Bazar,  Shariatpur-8000', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2691')
BEGIN
    UPDATE branches 
    SET branch_name = 'Tajumuddin Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Ahmed Bhaban (1st Floor), Hat Shashigonj Bazar,  Tazumuddin,', 
        status = 1 
    WHERE branch_code = '2691';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2691', 'Tajumuddin Branch', 'Ahmed Bhaban (1st Floor), Hat Shashigonj Bazar,  Tazumuddin,', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1479')
BEGIN
    UPDATE branches 
    SET branch_name = 'Tekerhat Branch', 
        zone_id = '1300', 
        zone_name = 'Barishal Zone', 
        address = 'Milk Vita Road, TekerhatBazar, Union: Khalia, PS and Upazilla: Rajoir,', 
        status = 1 
    WHERE branch_code = '1479';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1479', 'Tekerhat Branch', 'Milk Vita Road, TekerhatBazar, Union: Khalia, PS and Upazilla: Rajoir,', '1300', 'Barishal Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '341801')
BEGIN
    UPDATE branches 
    SET branch_name = 'Birampur Sub Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Jharna Super Shopping Complex (1st Floor), Holding-063400, Dinajpur-Dhaka Highway Road, Ward-05, Birampur Pourashava, PS- Birampur, Dist- Dinajpur', 
        status = 1 
    WHERE branch_code = '341801';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('341801', 'Birampur Sub Branch', 'Jharna Super Shopping Complex (1st Floor), Holding-063400, Dinajpur-Dhaka Highway Road, Ward-05, Birampur Pourashava, PS- Birampur, Dist- Dinajpur', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '343401')
BEGIN
    UPDATE branches 
    SET branch_name = 'Birganj Sub Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Owahed Plaza (1st Floor), Holding 81, Khansama Road, Birganj, Dinajpur', 
        status = 1 
    WHERE branch_code = '343401';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('343401', 'Birganj Sub Branch', 'Owahed Plaza (1st Floor), Holding 81, Khansama Road, Birganj, Dinajpur', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3368')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bogura Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Habib Mansion (1st floor), Kabi Nazrul Islam Road ,Bogura-5800', 
        status = 1 
    WHERE branch_code = '3368';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3368', 'Bogura Branch', 'Habib Mansion (1st floor), Kabi Nazrul Islam Road ,Bogura-5800', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1500')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bogura Zone', 
        zone_id = '1180', 
        zone_name = 'Bogura Zone', 
        address = 'Habib Mansion, Kabi Nazrul Islam Road, Bogura-5800', 
        status = 1 
    WHERE branch_code = '1500';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1500', 'Bogura Zone', 'Habib Mansion, Kabi Nazrul Islam Road, Bogura-5800', '1180', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '350901')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dhaperhat Sub Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Palanpara, 6 Dhaperhat Union, Sadullapur, Gaibandha', 
        status = 1 
    WHERE branch_code = '350901';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('350901', 'Dhaperhat Sub Branch', 'Palanpara, 6 Dhaperhat Union, Sadullapur, Gaibandha', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3434')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dinajpur Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Mokbul Mansion (1st Floor), Maldahpatty,', 
        status = 1 
    WHERE branch_code = '3434';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3434', 'Dinajpur Branch', 'Mokbul Mansion (1st Floor), Maldahpatty,', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3509')
BEGIN
    UPDATE branches 
    SET branch_name = 'Gaibandha Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Park Road, Gaibandha-5700', 
        status = 1 
    WHERE branch_code = '3509';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3509', 'Gaibandha Branch', 'Park Road, Gaibandha-5700', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3558')
BEGIN
    UPDATE branches 
    SET branch_name = 'Joypurhat Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Sarwardi Market, Sadar Road', 
        status = 1 
    WHERE branch_code = '3558';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3558', 'Joypurhat Branch', 'Sarwardi Market, Sadar Road', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3608')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kurigram Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'N.R Plaza,Bazar Road Kurigram-5600', 
        status = 1 
    WHERE branch_code = '3608';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3608', 'Kurigram Branch', 'N.R Plaza,Bazar Road Kurigram-5600', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3657')
BEGIN
    UPDATE branches 
    SET branch_name = 'Lalmonirhat Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Goshala Road, Ward No - 3, Holding No. -07/935, Lalmonirhat-5500', 
        status = 1 
    WHERE branch_code = '3657';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3657', 'Lalmonirhat Branch', 'Goshala Road, Ward No - 3, Holding No. -07/935, Lalmonirhat-5500', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3772')
BEGIN
    UPDATE branches 
    SET branch_name = 'Naogaon Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Mofizuddin Market, Main Road', 
        status = 1 
    WHERE branch_code = '3772';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3772', 'Naogaon Branch', 'Mofizuddin Market, Main Road', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '377201')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nazipur Sub Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Uttara Plaza (1st floor), 865, Dhamurhat Road, Potnitola, Noagaon', 
        status = 1 
    WHERE branch_code = '377201';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('377201', 'Nazipur Sub Branch', 'Uttara Plaza (1st floor), 865, Dhamurhat Road, Potnitola, Noagaon', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3855')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nilphamari Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Poura Market, Nilphamary-5300', 
        status = 1 
    WHERE branch_code = '3855';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3855', 'Nilphamari Branch', 'Poura Market, Nilphamary-5300', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0601')
BEGIN
    UPDATE branches 
    SET branch_name = 'Panchagarh Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Holding No.1524, Kadomtola Road, Ward No. 03, Panchagarh Paurasova', 
        status = 1 
    WHERE branch_code = '0601';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0601', 'Panchagarh Branch', 'Holding No.1524, Kadomtola Road, Ward No. 03, Panchagarh Paurasova', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3418')
BEGIN
    UPDATE branches 
    SET branch_name = 'Phulbari Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Holding No-148, Sadar Road, Ward No-5, Phulbari Pourasava', 
        status = 1 
    WHERE branch_code = '3418';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3418', 'Phulbari Branch', 'Holding No-148, Sadar Road, Ward No-5, Phulbari Pourasava', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4069')
BEGIN
    UPDATE branches 
    SET branch_name = 'Poura Park Market Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Poura Park Market (1st Floor),  Station Road,Rangpur-5400', 
        status = 1 
    WHERE branch_code = '4069';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4069', 'Poura Park Market Branch', 'Poura Park Market (1st Floor),  Station Road,Rangpur-5400', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3426')
BEGIN
    UPDATE branches 
    SET branch_name = 'Pulhat Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Pulhat Bazar,Kotwali, Dinajpur-5200', 
        status = 1 
    WHERE branch_code = '3426';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3426', 'Pulhat Branch', 'Pulhat Bazar,Kotwali, Dinajpur-5200', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4085')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rangpur Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Dewanbari Road, Lohapotti', 
        status = 1 
    WHERE branch_code = '4085';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4085', 'Rangpur Branch', 'Dewanbari Road, Lohapotti', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4077')
BEGIN
    UPDATE branches 
    SET branch_name = 'Saidpur Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = '41-42, Khaled Market (1st floor), Shahid Dr. Zikrul Haque Road, Saidpur,', 
        status = 1 
    WHERE branch_code = '4077';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4077', 'Saidpur Branch', '41-42, Khaled Market (1st floor), Shahid Dr. Zikrul Haque Road, Saidpur,', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4168')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shahjadpur Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Municipal Holding No.: 357 (1st Floor), Mouza-Dariapur, P.O/P.S.: Shahajadpur', 
        status = 1 
    WHERE branch_code = '4168';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4168', 'Shahjadpur Branch', 'Municipal Holding No.: 357 (1st Floor), Mouza-Dariapur, P.O/P.S.: Shahajadpur', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '336801')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sherpur Sub Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Rubi Complex (1st Floor) Holding No-4049, Dhaka-Sherpur Road, Ward No-07, Sherpur Pourashava, PS-Sherpur, Bogura', 
        status = 1 
    WHERE branch_code = '336801';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('336801', 'Sherpur Sub Branch', 'Rubi Complex (1st Floor) Holding No-4049, Dhaka-Sherpur Road, Ward No-07, Sherpur Pourashava, PS-Sherpur, Bogura', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4119')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sirajgonj Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = '210, S.S. Road, Babu Plaza', 
        status = 1 
    WHERE branch_code = '4119';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4119', 'Sirajgonj Branch', '210, S.S. Road, Babu Plaza', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3442')
BEGIN
    UPDATE branches 
    SET branch_name = 'Station Road Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Abdur Rahim Super Market, Station Road,Dinajpur-5200', 
        status = 1 
    WHERE branch_code = '3442';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3442', 'Station Road Branch', 'Abdur Rahim Super Market, Station Road,Dinajpur-5200', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4127')
BEGIN
    UPDATE branches 
    SET branch_name = 'Subgacha Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'R.M Super Market (1st Floor), Alampur Chowrasta,  Kazipur Pourashava, Kazipur,', 
        status = 1 
    WHERE branch_code = '4127';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4127', 'Subgacha Branch', 'R.M Super Market (1st Floor), Alampur Chowrasta,  Kazipur Pourashava, Kazipur,', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4150')
BEGIN
    UPDATE branches 
    SET branch_name = 'Thakurgaon Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Mouchak Super Market, 162, New Circular Road,', 
        status = 1 
    WHERE branch_code = '4150';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4150', 'Thakurgaon Branch', 'Mouchak Super Market, 162, New Circular Road,', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4135')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ullapara Branch', 
        zone_id = '1500', 
        zone_name = 'Bogura Zone', 
        address = 'Selim Plaza (1st Floor), Thana Road, Ullapara', 
        status = 1 
    WHERE branch_code = '4135';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4135', 'Ullapara Branch', 'Selim Plaza (1st Floor), Thana Road, Ullapara', '1500', 'Bogura Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0117')
BEGIN
    UPDATE branches 
    SET branch_name = 'Agrabad Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '74, Agrabad C/A, G.P.O. Box No.: 756', 
        status = 1 
    WHERE branch_code = '0117';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0117', 'Agrabad Branch', '74, Agrabad C/A, G.P.O. Box No.: 756', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '024002')
BEGIN
    UPDATE branches 
    SET branch_name = 'Akbar Hat Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Babul Market (1st floor), Akbarhat, 19 Amanullah Union, Swandip, Chattogram', 
        status = 1 
    WHERE branch_code = '024002';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('024002', 'Akbar Hat Sub Branch', 'Babul Market (1st floor), Akbarhat, 19 Amanullah Union, Swandip, Chattogram', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0027')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bandarban Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Bandarban', 
        status = 1 
    WHERE branch_code = '0027';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0027', 'Bandarban Branch', 'Bandarban', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0190')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bandartila Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '319/344, Jamal Shopping Centre(1st floor) Sailors Colony, EPZ, Chattogram.', 
        status = 1 
    WHERE branch_code = '0190';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0190', 'Bandartila Branch', '319/344, Jamal Shopping Centre(1st floor) Sailors Colony, EPZ, Chattogram.', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1034')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bibirhat Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '12-13, NF Market, Eidgaon Road, Fatikchari, Chattogram', 
        status = 1 
    WHERE branch_code = '1034';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1034', 'Bibirhat Branch', '12-13, NF Market, Eidgaon Road, Fatikchari, Chattogram', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0035')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chakaria Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Safe Ocean City (1st floor), Holding 1420, Ward 8, Chakaria, Cox''s Bazar', 
        status = 1 
    WHERE branch_code = '0035';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0035', 'Chakaria Branch', 'Safe Ocean City (1st floor), Holding 1420, Ward 8, Chakaria, Cox''s Bazar', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0125')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chaktai Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '19, New Chaktai, Chalpatti', 
        status = 1 
    WHERE branch_code = '0125';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0125', 'Chaktai Branch', '19, New Chaktai, Chalpatti', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1600')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chattogram Zone', 
        zone_id = '1180', 
        zone_name = 'Chattogram Zone', 
        address = '74, Agrabad C/A, Chattogram', 
        status = 1 
    WHERE branch_code = '1600';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1600', 'Chattogram Zone', '74, Agrabad C/A, Chattogram', '1180', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0257')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chawk Bazar (CTG) Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Hossain Complex, Holding No. 404, Kapashgola Road Chattogram City Corporation', 
        status = 1 
    WHERE branch_code = '0257';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0257', 'Chawk Bazar (CTG) Branch', 'Hossain Complex, Holding No. 404, Kapashgola Road Chattogram City Corporation', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0398')
BEGIN
    UPDATE branches 
    SET branch_name = 'Coxs Bazar Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Zia Complex, South Laldighirpar, Coxs Bazar-4700', 
        status = 1 
    WHERE branch_code = '0398';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0398', 'Coxs Bazar Branch', 'Zia Complex, South Laldighirpar, Coxs Bazar-4700', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0083')
BEGIN
    UPDATE branches 
    SET branch_name = 'Halishahar Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'N.N. Tower (1st Floor), P.C. Road, Holding # 1546, P.O:Rampur, P.S: Halishahar.', 
        status = 1 
    WHERE branch_code = '0083';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0083', 'Halishahar Branch', 'N.N. Tower (1st Floor), P.C. Road, Holding # 1546, P.O:Rampur, P.S: Halishahar.', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '011702')
BEGIN
    UPDATE branches 
    SET branch_name = 'Hathazari Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'A K (1st Floor), Holding 25, Ramgarh Road, Hathazari, Chattogram', 
        status = 1 
    WHERE branch_code = '011702';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('011702', 'Hathazari Sub Branch', 'A K (1st Floor), Holding 25, Ramgarh Road, Hathazari, Chattogram', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0232')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jubilee Road Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Pedrollo Plaza (1st Floor), 5, Jubilee Road', 
        status = 1 
    WHERE branch_code = '0232';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0232', 'Jubilee Road Branch', 'Pedrollo Plaza (1st Floor), 5, Jubilee Road', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0141')
BEGIN
    UPDATE branches 
    SET branch_name = 'Katghar Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Noor Shopping Centre, Holding No.: 988/1694 M.A Aziz Road, Word No.: 4, Chattogram City Corp.', 
        status = 1 
    WHERE branch_code = '0141';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0141', 'Katghar Branch', 'Noor Shopping Centre, Holding No.: 988/1694 M.A Aziz Road, Word No.: 4, Chattogram City Corp.', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0010')
BEGIN
    UPDATE branches 
    SET branch_name = 'Khagrachari Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Khagrachari', 
        status = 1 
    WHERE branch_code = '0010';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0010', 'Khagrachari Branch', 'Khagrachari', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0158')
BEGIN
    UPDATE branches 
    SET branch_name = 'Khatungonj Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'M. J. Trade Centre (2nd floor), 263/284,  Khatungong, Chattogram-4000', 
        status = 1 
    WHERE branch_code = '0158';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0158', 'Khatungonj Branch', 'M. J. Trade Centre (2nd floor), 263/284,  Khatungong, Chattogram-4000', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0166')
BEGIN
    UPDATE branches 
    SET branch_name = 'Laldighi Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '120, Laldighi West, P.S.: Kotwali', 
        status = 1 
    WHERE branch_code = '0166';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0166', 'Laldighi Branch', '120, Laldighi West, P.S.: Kotwali', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0174')
BEGIN
    UPDATE branches 
    SET branch_name = 'Lalkhan Bazar Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Madina mansion(1st Floor), 597/576, Motijharna Road, Lalkhan Bazar', 
        status = 1 
    WHERE branch_code = '0174';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0174', 'Lalkhan Bazar Branch', 'Madina mansion(1st Floor), 597/576, Motijharna Road, Lalkhan Bazar', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0265')
BEGIN
    UPDATE branches 
    SET branch_name = 'Lohagara Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Al-Amin Shopping Complex ( 1st Floor ), P.O. & P.S.-Lohagara, Chattogram-4396', 
        status = 1 
    WHERE branch_code = '0265';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0265', 'Lohagara Branch', 'Al-Amin Shopping Complex ( 1st Floor ), P.O. & P.S.-Lohagara, Chattogram-4396', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '028102')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mainimukh Bazar Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Satata Market (1st floor), Vill- Mainimukh Bazar, Union- 6 No. Mainimukh Union, PS- Langadu, Dist- Rangamati', 
        status = 1 
    WHERE branch_code = '028102';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('028102', 'Mainimukh Bazar Sub Branch', 'Satata Market (1st floor), Vill- Mainimukh Bazar, Union- 6 No. Mainimukh Union, PS- Langadu, Dist- Rangamati', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '001001')
BEGIN
    UPDATE branches 
    SET branch_name = 'Matiranga Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'B-Nabab Shoping Coplex 1st Floor Matiranga Pourasova PO,PS-Matiranga Matiranga-4450', 
        status = 1 
    WHERE branch_code = '001001';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('001001', 'Matiranga Sub Branch', 'B-Nabab Shoping Coplex 1st Floor Matiranga Pourasova PO,PS-Matiranga Matiranga-4450', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0182')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nasirabad Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Commerce View Complex (1st Floor), 191, CDA Avenue East Nasirabad', 
        status = 1 
    WHERE branch_code = '0182';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0182', 'Nasirabad Branch', 'Commerce View Complex (1st Floor), 191, CDA Avenue East Nasirabad', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '008301')
BEGIN
    UPDATE branches 
    SET branch_name = 'Pahartali Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Yakub Tower (2nd floor), 940/A, D T Road, Pahartali Bazar, Pahartali, Chattogram', 
        status = 1 
    WHERE branch_code = '008301';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('008301', 'Pahartali Sub Branch', 'Yakub Tower (2nd floor), 940/A, D T Road, Pahartali Bazar, Pahartali, Chattogram', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0711')
BEGIN
    UPDATE branches 
    SET branch_name = 'Patiya Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Tayabia Market (1st Floor), Station Road, Patiya', 
        status = 1 
    WHERE branch_code = '0711';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0711', 'Patiya Branch', 'Tayabia Market (1st Floor), Station Road, Patiya', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '001002')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ramgarh Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Yousuf Market (1st floor), 504, RamgarhBazar Road, Ramgarh, Khagrachari', 
        status = 1 
    WHERE branch_code = '001002';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('001002', 'Ramgarh Sub Branch', 'Yousuf Market (1st floor), 504, RamgarhBazar Road, Ramgarh, Khagrachari', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0281')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rangamati Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '109, banarupa, Rangamati Sadar', 
        status = 1 
    WHERE branch_code = '0281';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0281', 'Rangamati Branch', '109, banarupa, Rangamati Sadar', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '028101')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ranirhat Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Amena Super Market, Ranirhat, Modyyaghagra, Rajanagar, Rangunia, Chattogram', 
        status = 1 
    WHERE branch_code = '028101';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('028101', 'Ranirhat Sub Branch', 'Amena Super Market, Ranirhat, Modyyaghagra, Rajanagar, Rangunia, Chattogram', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '011701')
BEGIN
    UPDATE branches 
    SET branch_name = 'Raozan Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Anjuma Square (1st Floor) Holding- PH-47, Shah Latif Road, Ward-8, Roazan Pourashava, PS-Raozan, Chattogram', 
        status = 1 
    WHERE branch_code = '011701';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('011701', 'Raozan Sub Branch', 'Anjuma Square (1st Floor) Holding- PH-47, Shah Latif Road, Ward-8, Roazan Pourashava, PS-Raozan, Chattogram', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0224')
BEGIN
    UPDATE branches 
    SET branch_name = 'Reazuddin Bazar Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '1254, Reazuddin Bazar, Kotwaly', 
        status = 1 
    WHERE branch_code = '0224';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0224', 'Reazuddin Bazar Branch', '1254, Reazuddin Bazar, Kotwaly', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0208')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sadarghat Branch(CTG)', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = '38, sadarghat Road', 
        status = 1 
    WHERE branch_code = '0208';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0208', 'Sadarghat Branch(CTG)', '38, sadarghat Road', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0240')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sandwip Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Bismillah Plaza, Guptachara Sarak, Ward no. 08, Sandwip Pourashava, P.S.- Sandwip', 
        status = 1 
    WHERE branch_code = '0240';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0240', 'Sandwip Branch', 'Bismillah Plaza, Guptachara Sarak, Ward no. 08, Sandwip Pourashava, P.S.- Sandwip', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0216')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sheikh Mujib Road Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Saima Vhandar Market,H.309,W.24, Shekh Mujib Road Chattogram City Corporation, P.S.: Doublemooring', 
        status = 1 
    WHERE branch_code = '0216';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0216', 'Sheikh Mujib Road Branch', 'Saima Vhandar Market,H.309,W.24, Shekh Mujib Road Chattogram City Corporation, P.S.: Doublemooring', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '024001')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shiber Hat Sub Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'Maa Plaza (1st Floor), 15 Maitbhangha, Swandip, Chattogram', 
        status = 1 
    WHERE branch_code = '024001';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('024001', 'Shiber Hat Sub Branch', 'Maa Plaza (1st Floor), 15 Maitbhangha, Swandip, Chattogram', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0133')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sitakunda Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'AZIZ MARKET (1ST FLOOR) 447 DT ROAD, SITAKUNDA,', 
        status = 1 
    WHERE branch_code = '0133';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0133', 'Sitakunda Branch', 'AZIZ MARKET (1ST FLOOR) 447 DT ROAD, SITAKUNDA,', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0030')
BEGIN
    UPDATE branches 
    SET branch_name = 'Teknaf Branch', 
        zone_id = '1600', 
        zone_name = 'Chattogram Zone', 
        address = 'A. Salam Market, BGB Road, Teknaf', 
        status = 1 
    WHERE branch_code = '0030';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0030', 'Teknaf Branch', 'A. Salam Market, BGB Road, Teknaf', '1600', 'Chattogram Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1545')
BEGIN
    UPDATE branches 
    SET branch_name = 'Corporate Branch', 
        zone_id = '1545', 
        zone_name = 'Corporate', 
        address = '47, Shahid Bir Uttam Asfaqus Samad Sarak (90, Motijheel, C/A), Dhaka', 
        status = 1 
    WHERE branch_code = '1545';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1545', 'Corporate Branch', '47, Shahid Bir Uttam Asfaqus Samad Sarak (90, Motijheel, C/A), Dhaka', '1545', 'Corporate', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0331')
BEGIN
    UPDATE branches 
    SET branch_name = 'BGSL Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Bakhrabad Gas System LTD. Complex , Chapapur', 
        status = 1 
    WHERE branch_code = '0331';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0331', 'BGSL Branch', 'Bakhrabad Gas System LTD. Complex , Chapapur', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0042')
BEGIN
    UPDATE branches 
    SET branch_name = 'Baraiyarhat Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Hawa Bhaban (Ground Floor), Baraiyarhat, Mirsarai,', 
        status = 1 
    WHERE branch_code = '0042';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0042', 'Baraiyarhat Branch', 'Hawa Bhaban (Ground Floor), Baraiyarhat, Mirsarai,', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0695')
BEGIN
    UPDATE branches 
    SET branch_name = 'Basurhat Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Mohammadi Super Market (1st Floor), P.O: Basurhat; P.S: Companigonj; Dist: Noakhali', 
        status = 1 
    WHERE branch_code = '0695';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0695', 'Basurhat Branch', 'Mohammadi Super Market (1st Floor), P.O: Basurhat; P.S: Companigonj; Dist: Noakhali', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0653')
BEGIN
    UPDATE branches 
    SET branch_name = 'Begumganj Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Noakhali Zilla Parishad, Super Market Building, Begumganj Chowrasta, Noakhali-3821', 
        status = 1 
    WHERE branch_code = '0653';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0653', 'Begumganj Branch', 'Noakhali Zilla Parishad, Super Market Building, Begumganj Chowrasta, Noakhali-3821', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0422')
BEGIN
    UPDATE branches 
    SET branch_name = 'Birinchi Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Godum Quarter, Feni Sadar, Feni-3900', 
        status = 1 
    WHERE branch_code = '0422';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0422', 'Birinchi Branch', 'Godum Quarter, Feni Sadar, Feni-3900', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0018')
BEGIN
    UPDATE branches 
    SET branch_name = 'Brahmanbaria Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Ahmed Manshion(1st Floor), Sarok Bazar,Brahmanbaria – 3400', 
        status = 1 
    WHERE branch_code = '0018';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0018', 'Brahmanbaria Branch', 'Ahmed Manshion(1st Floor), Sarok Bazar,Brahmanbaria – 3400', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0059')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chandina Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Haji Abdul Hamid Member Market, Holding # 1218, Thana Road, Ward# 5, Chandina Pourashova, Chandina', 
        status = 1 
    WHERE branch_code = '0059';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0059', 'Chandina Branch', 'Haji Abdul Hamid Member Market, Holding # 1218, Thana Road, Ward# 5, Chandina Pourashova, Chandina', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0067')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chandpur Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = '50/55 Akhanda Market,Cumilla Road, Chandpur-3600', 
        status = 1 
    WHERE branch_code = '0067';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0067', 'Chandpur Branch', '50/55 Akhanda Market,Cumilla Road, Chandpur-3600', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0547')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chandragonj Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Chandragonj Bazar,Chandragonj, Laxmipur-3708 Laxmipur Sadar,', 
        status = 1 
    WHERE branch_code = '0547';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0547', 'Chandragonj Branch', 'Chandragonj Bazar,Chandragonj, Laxmipur-3708 Laxmipur Sadar,', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '069501')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chaprashirhat Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Post Office: Chaprashirhat Thana: Kabirhat Chaprashirhat Noakhali', 
        status = 1 
    WHERE branch_code = '069501';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('069501', 'Chaprashirhat Sub Branch', 'Post Office: Chaprashirhat Thana: Kabirhat Chaprashirhat Noakhali', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0638')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chowmuhani Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = '124, Kalitola Road, Haque Building, Chowmuhoni Pouroshova, Begumgonj.', 
        status = 1 
    WHERE branch_code = '0638';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0638', 'Chowmuhani Branch', '124, Kalitola Road, Haque Building, Chowmuhoni Pouroshova, Begumgonj.', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0075')
BEGIN
    UPDATE branches 
    SET branch_name = 'Companigonj Branch (Cumilla)', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Haji Tower, Companigonj Bazar, Union: Nabipur (West), P.S.- Muradnagar', 
        status = 1 
    WHERE branch_code = '0075';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0075', 'Companigonj Branch (Cumilla)', 'Haji Tower, Companigonj Bazar, Union: Nabipur (West), P.S.- Muradnagar', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0315')
BEGIN
    UPDATE branches 
    SET branch_name = 'Cumilla Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = '115/1-2, Nazrul Avenue, Ray Complex, Kandirpar', 
        status = 1 
    WHERE branch_code = '0315';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0315', 'Cumilla Branch', '115/1-2, Nazrul Avenue, Ray Complex, Kandirpar', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1000')
BEGIN
    UPDATE branches 
    SET branch_name = 'Cumilla Zone', 
        zone_id = '1180', 
        zone_name = 'Cumilla Zone', 
        address = '115/1-2, Nazrul Avenue, Kandirpar, Cumilla', 
        status = 1 
    WHERE branch_code = '1000';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1000', 'Cumilla Zone', '115/1-2, Nazrul Avenue, Kandirpar, Cumilla', '1180', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '069502')
BEGIN
    UPDATE branches 
    SET branch_name = 'Daganbhuiyan Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Bulu Shopping Complex, Laxmipur, Daganbhuiyan, Feni', 
        status = 1 
    WHERE branch_code = '069502';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('069502', 'Daganbhuiyan Sub Branch', 'Bulu Shopping Complex, Laxmipur, Daganbhuiyan, Feni', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0026')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dharkhar Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Tantor Bazar, Akhaura', 
        status = 1 
    WHERE branch_code = '0026';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0026', 'Dharkhar Branch', 'Tantor Bazar, Akhaura', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '063801')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dilder Market Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Golden Plaza (1st Floor), Dilder Market, Kabilpur, Senbag, Noakhali', 
        status = 1 
    WHERE branch_code = '063801';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('063801', 'Dilder Market Sub Branch', 'Golden Plaza (1st Floor), Dilder Market, Kabilpur, Senbag, Noakhali', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '005901')
BEGIN
    UPDATE branches 
    SET branch_name = 'Elliotganj Bazar Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Munshi Mir Kashem Super Market-2 (1st floor), Elliotganj Bazar, Mubarakpur, Union 19, Daudkandi, Cumilla', 
        status = 1 
    WHERE branch_code = '005901';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('005901', 'Elliotganj Bazar Sub Branch', 'Munshi Mir Kashem Super Market-2 (1st floor), Elliotganj Bazar, Mubarakpur, Union 19, Daudkandi, Cumilla', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0430')
BEGIN
    UPDATE branches 
    SET branch_name = 'Feni Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Jamuna Shopping Center (1st Floor) , 426-427-429, Trunk Road', 
        status = 1 
    WHERE branch_code = '0430';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0430', 'Feni Branch', 'Jamuna Shopping Center (1st Floor) , 426-427-429, Trunk Road', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0034')
BEGIN
    UPDATE branches 
    SET branch_name = 'Gopinathpur Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Gopinathpur, Kasba, Brahmanbaria-3464', 
        status = 1 
    WHERE branch_code = '0034';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0034', 'Gopinathpur Branch', 'Gopinathpur, Kasba, Brahmanbaria-3464', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '006702')
BEGIN
    UPDATE branches 
    SET branch_name = 'Hajigonj Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Hajigonj Tower (1st Floor), Holding 793, Hajigonj Bazar Road, Chandpur', 
        status = 1 
    WHERE branch_code = '006702';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('006702', 'Hajigonj Sub Branch', 'Hajigonj Tower (1st Floor), Holding 793, Hajigonj Bazar Road, Chandpur', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '067901')
BEGIN
    UPDATE branches 
    SET branch_name = 'Hatiya Bazar Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Ishita Tower (1st Floor), Kajirtek, 75 Boyarchar, Harni, Hatiya, Noakhali', 
        status = 1 
    WHERE branch_code = '067901';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('067901', 'Hatiya Bazar Sub Branch', 'Ishita Tower (1st Floor), Kajirtek, 75 Boyarchar, Harni, Hatiya, Noakhali', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0029')
BEGIN
    UPDATE branches 
    SET branch_name = 'Hatiya Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Noakhali', 
        status = 1 
    WHERE branch_code = '0029';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0029', 'Hatiya Branch', 'Noakhali', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0036')
BEGIN
    UPDATE branches 
    SET branch_name = 'Laksam Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Jalal Market, Bank Road, Daulatganj Bazar, Laksam, Cumilla -3570', 
        status = 1 
    WHERE branch_code = '0036';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0036', 'Laksam Branch', 'Jalal Market, Bank Road, Daulatganj Bazar, Laksam, Cumilla -3570', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0539')
BEGIN
    UPDATE branches 
    SET branch_name = 'Laxmipur Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Siddique Tower (1st Floor),  Uttar Bazar Main Road', 
        status = 1 
    WHERE branch_code = '0539';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0539', 'Laxmipur Branch', 'Siddique Tower (1st Floor),  Uttar Bazar Main Road', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0687')
BEGIN
    UPDATE branches 
    SET branch_name = 'Maijdee Court Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Main Road, Maijdee Court', 
        status = 1 
    WHERE branch_code = '0687';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0687', 'Maijdee Court Branch', 'Main Road, Maijdee Court', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0019')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mudaforgonj Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Jabber Super Market, Mudaforgonj Bazar Union: Mudaforgonj, PS: Laksham', 
        status = 1 
    WHERE branch_code = '0019';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0019', 'Mudaforgonj Branch', 'Jabber Super Market, Mudaforgonj Bazar Union: Mudaforgonj, PS: Laksham', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '031501')
BEGIN
    UPDATE branches 
    SET branch_name = 'Paduar Bazar Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Abdur Rahman Super Marker (1st floor), Srimantapur Laksham Road, Cumilla', 
        status = 1 
    WHERE branch_code = '031501';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('031501', 'Paduar Bazar Sub Branch', 'Abdur Rahman Super Marker (1st floor), Srimantapur Laksham Road, Cumilla', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '006701')
BEGIN
    UPDATE branches 
    SET branch_name = 'Puran Bazar Sub Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Ibrahim Mansion (1st Floor), Holding 724, Ward 1, Goalpatti Road, Chandpur', 
        status = 1 
    WHERE branch_code = '006701';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('006701', 'Puran Bazar Sub Branch', 'Ibrahim Mansion (1st Floor), Holding 724, Ward 1, Goalpatti Road, Chandpur', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0554')
BEGIN
    UPDATE branches 
    SET branch_name = 'Raipur Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'mujib Plaza (1st Floor), P.O.: Raipur', 
        status = 1 
    WHERE branch_code = '0554';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0554', 'Raipur Branch', 'mujib Plaza (1st Floor), P.O.: Raipur', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0323')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rajgonj Road Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Hazi Safar Ali Plaza(1st Floor), Rajganj Road, Chatipotti', 
        status = 1 
    WHERE branch_code = '0323';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0323', 'Rajgonj Road Branch', 'Hazi Safar Ali Plaza(1st Floor), Rajganj Road, Chatipotti', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0679')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sonapur Branch', 
        zone_id = '1000', 
        zone_name = 'Cumilla Zone', 
        address = 'Sonapur P.O.- Sonapur, Noakhali-3800', 
        status = 1 
    WHERE branch_code = '0679';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0679', 'Sonapur Branch', 'Sonapur P.O.- Sonapur, Noakhali-3800', '1000', 'Cumilla Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1024')
BEGIN
    UPDATE branches 
    SET branch_name = 'Aulad Hossain Market Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '104, Airport Road, Aulad Hossain Market(1st Floor) Tejgaon', 
        status = 1 
    WHERE branch_code = '1024';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1024', 'Aulad Hossain Market Branch', '104, Airport Road, Aulad Hossain Market(1st Floor) Tejgaon', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1693')
BEGIN
    UPDATE branches 
    SET branch_name = 'Badda Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Jahanara Plaza, Holding No.: F-15, Middle Badda Pragati Sarani, PO/PS: Badda', 
        status = 1 
    WHERE branch_code = '1693';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1693', 'Badda Branch', 'Jahanara Plaza, Holding No.: F-15, Middle Badda Pragati Sarani, PO/PS: Badda', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1644')
BEGIN
    UPDATE branches 
    SET branch_name = 'Banasree Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'B.H. Nibash, Holding No.#A-22, Road No.#2, SouthBanasree, Khilgaon, Dhaka South City Corp.', 
        status = 1 
    WHERE branch_code = '1644';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1644', 'Banasree Branch', 'B.H. Nibash, Holding No.#A-22, Road No.#2, SouthBanasree, Khilgaon, Dhaka South City Corp.', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1040')
BEGIN
    UPDATE branches 
    SET branch_name = 'Banga Bandhu Avenue Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '12 Banga Bandhu Avenue', 
        status = 1 
    WHERE branch_code = '1040';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1040', 'Banga Bandhu Avenue Branch', '12 Banga Bandhu Avenue', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '169301')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bashundhara Sub Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Syed Ali Super Amrket (1st floor), Ka-11/2/D, Basundhara Road, Vatara, Dhaka', 
        status = 1 
    WHERE branch_code = '169301';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('169301', 'Bashundhara Sub Branch', 'Syed Ali Super Amrket (1st floor), Ka-11/2/D, Basundhara Road, Vatara, Dhaka', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0177')
BEGIN
    UPDATE branches 
    SET branch_name = 'Circle-1 Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Giasuddin Tower, Holding-AV-3 1, G.S.C.A Bir Uttam Khandakar Sarak', 
        status = 1 
    WHERE branch_code = '0177';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0177', 'Circle-1 Branch', 'Giasuddin Tower, Holding-AV-3 1, G.S.C.A Bir Uttam Khandakar Sarak', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '5000')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dhaka Central Zone', 
        zone_id = '1180', 
        zone_name = 'Dhaka Central Zone', 
        address = '47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel, Dhaka-1000', 
        status = 1 
    WHERE branch_code = '5000';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('5000', 'Dhaka Central Zone', '47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel, Dhaka-1000', '1180', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1107')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dilkusha Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '42, Dilkusha, C/A', 
        status = 1 
    WHERE branch_code = '1107';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1107', 'Dilkusha Branch', '42, Dilkusha, C/A', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1586')
BEGIN
    UPDATE branches 
    SET branch_name = 'Eastern Plaza Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Eastern Plaza(4th Floor), 70/5/48, Bir Uttam CR Dutta Sarak, Hatirpul, Dhaka-1205', 
        status = 1 
    WHERE branch_code = '1586';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1586', 'Eastern Plaza Branch', 'Eastern Plaza(4th Floor), 70/5/48, Bir Uttam CR Dutta Sarak, Hatirpul, Dhaka-1205', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1461')
BEGIN
    UPDATE branches 
    SET branch_name = 'Eskaton Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '20, New Eskaton Road, Word No.35, Dhaka North City Cor., Eastern Tower(2nd Floor), P.O and P.S. Ramna', 
        status = 1 
    WHERE branch_code = '1461';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1461', 'Eskaton Branch', '20, New Eskaton Road, Word No.35, Dhaka North City Cor., Eastern Tower(2nd Floor), P.O and P.S. Ramna', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1131')
BEGIN
    UPDATE branches 
    SET branch_name = 'Fakirapool Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Sky View Trade Valley, Holding No- 66/1(1st Floor) Word No- 13, V.I.P. Road, Dhaka South City Corp.', 
        status = 1 
    WHERE branch_code = '1131';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1131', 'Fakirapool Branch', 'Sky View Trade Valley, Holding No- 66/1(1st Floor) Word No- 13, V.I.P. Road, Dhaka South City Corp.', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1511')
BEGIN
    UPDATE branches 
    SET branch_name = 'Foreign Exchange Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '69,Dilkhusha C/A', 
        status = 1 
    WHERE branch_code = '1511';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1511', 'Foreign Exchange Branch', '69,Dilkhusha C/A', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1354')
BEGIN
    UPDATE branches 
    SET branch_name = 'Fulbaria Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Hannan Mansion (1st Floor), 174, Siddique Bazar', 
        status = 1 
    WHERE branch_code = '1354';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1354', 'Fulbaria Branch', 'Hannan Mansion (1st Floor), 174, Siddique Bazar', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1164')
BEGIN
    UPDATE branches 
    SET branch_name = 'Green Road Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '77, Green Road (1st Floor),  Farmgate', 
        status = 1 
    WHERE branch_code = '1164';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1164', 'Green Road Branch', '77, Green Road (1st Floor),  Farmgate', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1594')
BEGIN
    UPDATE branches 
    SET branch_name = 'Gulshan Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Metropoliton Shopping Plaza(1st Floor), Gulshan Circle-2', 
        status = 1 
    WHERE branch_code = '1594';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1594', 'Gulshan Branch', 'Metropoliton Shopping Plaza(1st Floor), Gulshan Circle-2', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1081')
BEGIN
    UPDATE branches 
    SET branch_name = 'Hotel Intercontinental Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Sheraton Hotel Building,1, Minto Road, Shahbagh', 
        status = 1 
    WHERE branch_code = '1081';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1081', 'Hotel Intercontinental Branch', 'Sheraton Hotel Building,1, Minto Road, Shahbagh', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1578')
BEGIN
    UPDATE branches 
    SET branch_name = 'Hotel Ishakha International Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '89/3, Kakrail (1st Floor), Dhaka-1000', 
        status = 1 
    WHERE branch_code = '1578';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1578', 'Hotel Ishakha International Branch', '89/3, Kakrail (1st Floor), Dhaka-1000', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1537')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kawran Bazar Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '2, Jamuna Bhaban,2nd Floor, Kawran Bazar,', 
        status = 1 
    WHERE branch_code = '1537';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1537', 'Kawran Bazar Branch', '2, Jamuna Bhaban,2nd Floor, Kawran Bazar,', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1255')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ladies Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Girls Guide Building, 1, New Baily Road', 
        status = 1 
    WHERE branch_code = '1255';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1255', 'Ladies Branch', 'Girls Guide Building, 1, New Baily Road', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1297')
BEGIN
    UPDATE branches 
    SET branch_name = 'Malibagh Chowdhury Para Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '90-B, Malibagh Chowdhury Para, Dhaka-1200', 
        status = 1 
    WHERE branch_code = '1297';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1297', 'Malibagh Chowdhury Para Branch', '90-B, Malibagh Chowdhury Para, Dhaka-1200', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1347')
BEGIN
    UPDATE branches 
    SET branch_name = 'Moghbazar Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '185, SHAHID SHANGBADIK SALINA PARVIN SARAK, GRAND PLAZA SHOPPING MALL, 2ND FLOOR, MOGHBAZAR,', 
        status = 1 
    WHERE branch_code = '1347';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1347', 'Moghbazar Branch', '185, SHAHID SHANGBADIK SALINA PARVIN SARAK, GRAND PLAZA SHOPPING MALL, 2ND FLOOR, MOGHBAZAR,', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1628')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mohakhali Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '94, Mohakhali (1st Floor)', 
        status = 1 
    WHERE branch_code = '1628';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1628', 'Mohakhali Branch', '94, Mohakhali (1st Floor)', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1305')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mugdapara Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'Awal Super Market(1st Floor), 126/2, North Mugdapara', 
        status = 1 
    WHERE branch_code = '1305';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1305', 'Mugdapara Branch', 'Awal Super Market(1st Floor), 126/2, North Mugdapara', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1362')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nawabpur Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '150, Nawabpur Road, Dhaka-1100', 
        status = 1 
    WHERE branch_code = '1362';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1362', 'Nawabpur Branch', '150, Nawabpur Road, Dhaka-1100', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1453')
BEGIN
    UPDATE branches 
    SET branch_name = 'North Shahjahanpur Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '599, North Shahjahanpur, Dhaka-1217', 
        status = 1 
    WHERE branch_code = '1453';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1453', 'North Shahjahanpur Branch', '599, North Shahjahanpur, Dhaka-1217', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1685')
BEGIN
    UPDATE branches 
    SET branch_name = 'Panthapath Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = 'G. M. Complex, 150, Green Road ( 1st Floor ),  ( Green Road & Panthapath Crossing ),', 
        status = 1 
    WHERE branch_code = '1685';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1685', 'Panthapath Branch', 'G. M. Complex, 150, Green Road ( 1st Floor ),  ( Green Road & Panthapath Crossing ),', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1412')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ramna Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '21/1, Purana Paltan, Mukti Bhaban(1st Floor)', 
        status = 1 
    WHERE branch_code = '1412';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1412', 'Ramna Branch', '21/1, Purana Paltan, Mukti Bhaban(1st Floor)', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1420')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shantinagar Branch', 
        zone_id = '5000', 
        zone_name = 'Dhaka Central Zone', 
        address = '40 -41, Siddeswari Circular Road, KULSUM  (1st Floor), Dhaka-1217', 
        status = 1 
    WHERE branch_code = '1420';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1420', 'Shantinagar Branch', '40 -41, Siddeswari Circular Road, KULSUM  (1st Floor), Dhaka-1217', '5000', 'Dhaka Central Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1156')
BEGIN
    UPDATE branches 
    SET branch_name = 'AERE EPZ Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'P.O.: Dhaka EPZ, Dhamsona, P.S.: Ashulia, Savar', 
        status = 1 
    WHERE branch_code = '1156';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1156', 'AERE EPZ Branch', 'P.O.: Dhaka EPZ, Dhamsona, P.S.: Ashulia, Savar', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1016')
BEGIN
    UPDATE branches 
    SET branch_name = 'Amin Bazar Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Afzal Bepari Market, P.O.: Amin Bazar P.S.: Savar', 
        status = 1 
    WHERE branch_code = '1016';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1016', 'Amin Bazar Branch', 'Afzal Bepari Market, P.O.: Amin Bazar P.S.: Savar', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0178')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ashulia Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Bogbari Bazar,Ashulia, Savar, Dhaka', 
        status = 1 
    WHERE branch_code = '0178';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0178', 'Ashulia Branch', 'Bogbari Bazar,Ashulia, Savar, Dhaka', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1636')
BEGIN
    UPDATE branches 
    SET branch_name = 'BKSP Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'FORZON PLAZA (1st FLOOR), ZIRANI BAZAR,', 
        status = 1 
    WHERE branch_code = '1636';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1636', 'BKSP Branch', 'FORZON PLAZA (1st FLOOR), ZIRANI BAZAR,', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1560')
BEGIN
    UPDATE branches 
    SET branch_name = 'Banijya Shakha', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Goreb-E- Newaz Avenue, House No.34, Sector-13, Uttara', 
        status = 1 
    WHERE branch_code = '1560';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1560', 'Banijya Shakha', 'Goreb-E- Newaz Avenue, House No.34, Sector-13, Uttara', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1529')
BEGIN
    UPDATE branches 
    SET branch_name = 'Darus Salam Road Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = '2, Darus Salam Road (1st Floor),  Mirpur-1', 
        status = 1 
    WHERE branch_code = '1529';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1529', 'Darus Salam Road Branch', '2, Darus Salam Road (1st Floor),  Mirpur-1', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '7000')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dhaka North Zone', 
        zone_id = '1180', 
        zone_name = 'Dhaka North Zone', 
        address = 'Ahmed Plaza, Plot 6, Road 2, Sector 3, Uttara, Dhaka', 
        status = 1 
    WHERE branch_code = '7000';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('7000', 'Dhaka North Zone', 'Ahmed Plaza, Plot 6, Road 2, Sector 3, Uttara, Dhaka', '1180', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4169')
BEGIN
    UPDATE branches 
    SET branch_name = 'Gazipura Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Umme Solaiman Garden, 70/ Dhaka  Mymensingh Highway Road, Tongi, Gazipur', 
        status = 1 
    WHERE branch_code = '4169';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4169', 'Gazipura Branch', 'Umme Solaiman Garden, 70/ Dhaka  Mymensingh Highway Road, Tongi, Gazipur', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1925')
BEGIN
    UPDATE branches 
    SET branch_name = 'Gheor Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Dr. Shajahan''s House, Chaul Patty, Gheor Bazar, Gheor, Manikgonj.', 
        status = 1 
    WHERE branch_code = '1925';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1925', 'Gheor Branch', 'Dr. Shajahan''s House, Chaul Patty, Gheor Bazar, Gheor, Manikgonj.', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1222')
BEGIN
    UPDATE branches 
    SET branch_name = 'Joar Shahara Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = '5, Kabi Faruque Swarani, Nikunja-2,', 
        status = 1 
    WHERE branch_code = '1222';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1222', 'Joar Shahara Branch', '5, Kabi Faruque Swarani, Nikunja-2,', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1669')
BEGIN
    UPDATE branches 
    SET branch_name = 'Joydebpur Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Monju Tower (1 st floor), Autpara,Tangail Road, Chandona Chowrasta,', 
        status = 1 
    WHERE branch_code = '1669';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1669', 'Joydebpur Branch', 'Monju Tower (1 st floor), Autpara,Tangail Road, Chandona Chowrasta,', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1248')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kalabagan Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = '157, Lake Circus,Mirpur Road,  Kalabagan,', 
        status = 1 
    WHERE branch_code = '1248';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1248', 'Kalabagan Branch', '157, Lake Circus,Mirpur Road,  Kalabagan,', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '115601')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kaliakair Sub Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = '488, Akota Shopping Complex (2nd Floor), Kaliakair Bazar Road, Gazipur', 
        status = 1 
    WHERE branch_code = '115601';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('115601', 'Kaliakair Sub Branch', '488, Akota Shopping Complex (2nd Floor), Kaliakair Bazar Road, Gazipur', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1966')
BEGIN
    UPDATE branches 
    SET branch_name = 'Konabari Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Noor Mansion (1st Floor), Dhaka-Tangail Road, Konabari', 
        status = 1 
    WHERE branch_code = '1966';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1966', 'Konabari Branch', 'Noor Mansion (1st Floor), Dhaka-Tangail Road, Konabari', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1933')
BEGIN
    UPDATE branches 
    SET branch_name = 'Manikganj Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Karim Badal Super Market, Holding No.: 127-128 Shahid Rafique Sarak,Word No-06, Manikgonj P''shova', 
        status = 1 
    WHERE branch_code = '1933';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1933', 'Manikganj Branch', 'Karim Badal Super Market, Holding No.: 127-128 Shahid Rafique Sarak,Word No-06, Manikgonj P''shova', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1313')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mirpur Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'zahin Plaza(1st Floor), 28-29 Mazar Road, Gabtoli', 
        status = 1 
    WHERE branch_code = '1313';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1313', 'Mirpur Branch', 'zahin Plaza(1st Floor), 28-29 Mazar Road, Gabtoli', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0165')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mohammadpur Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Baitul Falah Jame Masjid, Holding # 88/A Sher Shah Suri Road, Dhaka North City Corporation', 
        status = 1 
    WHERE branch_code = '0165';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0165', 'Mohammadpur Branch', 'Baitul Falah Jame Masjid, Holding # 88/A Sher Shah Suri Road, Dhaka North City Corporation', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1958')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nabagram Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Vill. & P.O.: Nabagram P.S.: Manikganj', 
        status = 1 
    WHERE branch_code = '1958';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1958', 'Nabagram Branch', 'Vill. & P.O.: Nabagram P.S.: Manikganj', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1388')
BEGIN
    UPDATE branches 
    SET branch_name = 'Pallabi Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Shimanta Plaza (1st Floor),  26/D, Main Road No. 3, Sector-11, Pallabi, Mirpur', 
        status = 1 
    WHERE branch_code = '1388';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1388', 'Pallabi Branch', 'Shimanta Plaza (1st Floor),  26/D, Main Road No. 3, Sector-11, Pallabi, Mirpur', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1263')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rokeya Sarani Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = '1038, Shewrapara, Begum Rokeya Sarani Mirpur', 
        status = 1 
    WHERE branch_code = '1263';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1263', 'Rokeya Sarani Branch', '1038, Shewrapara, Begum Rokeya Sarani Mirpur', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1438')
BEGIN
    UPDATE branches 
    SET branch_name = 'Satmasjid Road Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = '741 Satmosjid Road, Dhanmondi R/A', 
        status = 1 
    WHERE branch_code = '1438';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1438', 'Satmasjid Road Branch', '741 Satmosjid Road, Dhanmondi R/A', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '193301')
BEGIN
    UPDATE branches 
    SET branch_name = 'Saturia Sub Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Marzina Bhaban (1st floor), Kaonnara, Saturia Bazar, Manikgonj', 
        status = 1 
    WHERE branch_code = '193301';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('193301', 'Saturia Sub Branch', 'Marzina Bhaban (1st floor), Kaonnara, Saturia Bazar, Manikgonj', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1446')
BEGIN
    UPDATE branches 
    SET branch_name = 'Savar Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Savar New Market (1st Floor), Dhaka Aricha Maha Sarak, Holding No.3, Savar Municipality', 
        status = 1 
    WHERE branch_code = '1446';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1446', 'Savar Branch', 'Savar New Market (1st Floor), Dhaka Aricha Maha Sarak, Holding No.3, Savar Municipality', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1941')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shibalaya Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Razzak Plaza, Tepra Bazar, Shibalaya,', 
        status = 1 
    WHERE branch_code = '1941';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1941', 'Shibalaya Branch', 'Razzak Plaza, Tepra Bazar, Shibalaya,', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1073')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shyamoli Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Pisci Culture Bhaban (1st Floor),  14, Shyamoli, Mohammadpur, Dhaka-1207', 
        status = 1 
    WHERE branch_code = '1073';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1073', 'Shyamoli Branch', 'Pisci Culture Bhaban (1st Floor),  14, Shyamoli, Mohammadpur, Dhaka-1207', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1677')
BEGIN
    UPDATE branches 
    SET branch_name = 'Tongi Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = '1/2, Islami market (1st Floor), Tongi Bazar, Tongi', 
        status = 1 
    WHERE branch_code = '1677';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1677', 'Tongi Branch', '1/2, Islami market (1st Floor), Tongi Bazar, Tongi', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1602')
BEGIN
    UPDATE branches 
    SET branch_name = 'Uttara Branch', 
        zone_id = '7000', 
        zone_name = 'Dhaka North Zone', 
        address = 'Ahmed Plaza, Plot no. 06, Road no. 02, Sector no. 03, Uttara, Dhaka.', 
        status = 1 
    WHERE branch_code = '1602';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1602', 'Uttara Branch', 'Ahmed Plaza, Plot no. 06, Road no. 02, Sector no. 03, Uttara, Dhaka.', '7000', 'Dhaka North Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1032')
BEGIN
    UPDATE branches 
    SET branch_name = 'Azimpur Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '48, Azimpur Road', 
        status = 1 
    WHERE branch_code = '1032';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1032', 'Azimpur Branch', '48, Azimpur Road', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1057')
BEGIN
    UPDATE branches 
    SET branch_name = 'Babu Bazar Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '3/4/A, Gopinath Dutta Kabiraj Street', 
        status = 1 
    WHERE branch_code = '1057';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1057', 'Babu Bazar Branch', '3/4/A, Gopinath Dutta Kabiraj Street', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1503')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bangla Bazar Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '37, Bangla Bazar', 
        status = 1 
    WHERE branch_code = '1503';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1503', 'Bangla Bazar Branch', '37, Bangla Bazar', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1065')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chawk Bazar (DHK) Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '5, Begum Bazar', 
        status = 1 
    WHERE branch_code = '1065';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1065', 'Chawk Bazar (DHK) Branch', '5, Begum Bazar', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '9000')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dhaka South Zone', 
        zone_id = '1180', 
        zone_name = 'Dhaka South Zone', 
        address = '31 Johnson Road, Dhaka-1100', 
        status = 1 
    WHERE branch_code = '9000';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('9000', 'Dhaka South Zone', '31 Johnson Road, Dhaka-1100', '1180', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1099')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dholaikhal Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '30/1, Lalmohan Saha Street,  Dholaikhal', 
        status = 1 
    WHERE branch_code = '1099';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1099', 'Dholaikhal Branch', '30/1, Lalmohan Saha Street,  Dholaikhal', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0172')
BEGIN
    UPDATE branches 
    SET branch_name = 'Donia Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Shahjahan Plaza, 848/11 Zia Sarani Road Donia', 
        status = 1 
    WHERE branch_code = '0172';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0172', 'Donia Branch', 'Shahjahan Plaza, 848/11 Zia Sarani Road Donia', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1115')
BEGIN
    UPDATE branches 
    SET branch_name = 'Elephant Road Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Alishan Complex (1st Floor), 300, Elephant Road', 
        status = 1 
    WHERE branch_code = '1115';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1115', 'Elephant Road Branch', 'Alishan Complex (1st Floor), 300, Elephant Road', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1123')
BEGIN
    UPDATE branches 
    SET branch_name = 'English Road Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '9/A, Malitola Lane (North South Road),', 
        status = 1 
    WHERE branch_code = '1123';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1123', 'English Road Branch', '9/A, Malitola Lane (North South Road),', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1172')
BEGIN
    UPDATE branches 
    SET branch_name = 'Hatkhola Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Lily Garden (1st floor), 29/4, K.M. Das Lane, Dhaka City Corporation, P.O.- Warri, P.S.-Sutrapur', 
        status = 1 
    WHERE branch_code = '1172';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1172', 'Hatkhola Branch', 'Lily Garden (1st floor), 29/4, K.M. Das Lane, Dhaka City Corporation, P.O.- Warri, P.S.-Sutrapur', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1198')
BEGIN
    UPDATE branches 
    SET branch_name = 'Imamgonj Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '28, Imamganj', 
        status = 1 
    WHERE branch_code = '1198';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1198', 'Imamgonj Branch', '28, Imamganj', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1206')
BEGIN
    UPDATE branches 
    SET branch_name = 'Islampur Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '95, Islampur Road', 
        status = 1 
    WHERE branch_code = '1206';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1206', 'Islampur Branch', '95, Islampur Road', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1214')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jatrabari Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '88/3,North Jatrabari(1st floor)', 
        status = 1 
    WHERE branch_code = '1214';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1214', 'Jatrabari Branch', '88/3,North Jatrabari(1st floor)', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1230')
BEGIN
    UPDATE branches 
    SET branch_name = 'Johnson Road Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Uttara Bank Limited, Johnson Road Branch, 31 Johnson Road, Dhaka-1100', 
        status = 1 
    WHERE branch_code = '1230';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1230', 'Johnson Road Branch', 'Uttara Bank Limited, Johnson Road Branch, 31 Johnson Road, Dhaka-1100', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0176')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kaligonj Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Awal Market, Union- Shuvaddya P.O. & P.S.- Keranigonj, Dhaka-1310', 
        status = 1 
    WHERE branch_code = '0176';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0176', 'Kaligonj Branch', 'Awal Market, Union- Shuvaddya P.O. & P.S.- Keranigonj, Dhaka-1310', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '140401')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kamrangirchar Sub Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Shah Jahan Market (1st floor), Holding 126, Aminbagh, Chand Masjid Road, Ward 56, Kamrangirchar, Dhaka', 
        status = 1 
    WHERE branch_code = '140401';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('140401', 'Kamrangirchar Sub Branch', 'Shah Jahan Market (1st floor), Holding 126, Aminbagh, Chand Masjid Road, Ward 56, Kamrangirchar, Dhaka', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1321')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mitford Road Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Rahman Mansion (1st, 2nd Floor) 48, Mitford Road (Bangshi Bazar) Ward-67, Dhk South City Corp', 
        status = 1 
    WHERE branch_code = '1321';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1321', 'Mitford Road Branch', 'Rahman Mansion (1st, 2nd Floor) 48, Mitford Road (Bangshi Bazar) Ward-67, Dhk South City Corp', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1339')
BEGIN
    UPDATE branches 
    SET branch_name = 'Moulvibazar Branch (DHK)', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '66, Moulavibazar', 
        status = 1 
    WHERE branch_code = '1339';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1339', 'Moulvibazar Branch (DHK)', '66, Moulavibazar', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1552')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nawabgonj Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Nawabganj', 
        status = 1 
    WHERE branch_code = '1552';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1552', 'Nawabgonj Branch', 'Nawabganj', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1495')
BEGIN
    UPDATE branches 
    SET branch_name = 'Naya Bazar Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '13-15,Nawab Yousuf Market(1st Floor)  Naya Bazar,Dhaka-1100', 
        status = 1 
    WHERE branch_code = '1495';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1495', 'Naya Bazar Branch', '13-15,Nawab Yousuf Market(1st Floor)  Naya Bazar,Dhaka-1100', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1370')
BEGIN
    UPDATE branches 
    SET branch_name = 'New Market Branch (DHK)', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '7, Mirpur Road, Nehar Bhaban (1st Floor), New Market', 
        status = 1 
    WHERE branch_code = '1370';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1370', 'New Market Branch (DHK)', '7, Mirpur Road, Nehar Bhaban (1st Floor), New Market', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1396')
BEGIN
    UPDATE branches 
    SET branch_name = 'Peelkhana Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Peelkhana Road, Lalbag', 
        status = 1 
    WHERE branch_code = '1396';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1396', 'Peelkhana Branch', 'Peelkhana Road, Lalbag', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1404')
BEGIN
    UPDATE branches 
    SET branch_name = 'Posta Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '90,Water Works Road,', 
        status = 1 
    WHERE branch_code = '1404';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1404', 'Posta Branch', '90,Water Works Road,', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1289')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sadarghat Branch (DHK)', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = 'Rahmatullah Mansion, 5/1/1, Simpson Road sadarghat', 
        status = 1 
    WHERE branch_code = '1289';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1289', 'Sadarghat Branch (DHK)', 'Rahmatullah Mansion, 5/1/1, Simpson Road sadarghat', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1487')
BEGIN
    UPDATE branches 
    SET branch_name = 'Tipu Sultan Road Branch', 
        zone_id = '9000', 
        zone_name = 'Dhaka South Zone', 
        address = '20,Tipu Sultan Road,Sutrapur', 
        status = 1 
    WHERE branch_code = '1487';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1487', 'Tipu Sultan Road Branch', '20,Tipu Sultan Road,Sutrapur', '9000', 'Dhaka South Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1180')
BEGIN
    UPDATE branches 
    SET branch_name = 'Head Office', 
        zone_id = '0000', 
        zone_name = 'Head Office', 
        address = '47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel C/A, Dhaka-1000', 
        status = 1 
    WHERE branch_code = '1180';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1180', 'Head Office', '47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel C/A, Dhaka-1000', '0000', 'Head Office', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2519')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bagerhat Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Holding No.-158, Main Road, Word No. #5, Bagerhat Pourashava, P.S: Bagerhat.', 
        status = 1 
    WHERE branch_code = '2519';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2519', 'Bagerhat Branch', 'Holding No.-158, Main Road, Word No. #5, Bagerhat Pourashava, P.S: Bagerhat.', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2758')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chuadanga Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Anowar Tower, Ferry Ghat Road Chuadanga-7200', 
        status = 1 
    WHERE branch_code = '2758';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2758', 'Chuadanga Branch', 'Anowar Tower, Ferry Ghat Road Chuadanga-7200', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2956')
BEGIN
    UPDATE branches 
    SET branch_name = 'Daulatpur Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Upper Jeshore Road, Daulatpur', 
        status = 1 
    WHERE branch_code = '2956';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2956', 'Daulatpur Branch', 'Upper Jeshore Road, Daulatpur', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1719')
BEGIN
    UPDATE branches 
    SET branch_name = 'Gopalgonj Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Ibrahim Plaza, 56/1, Batasa Patty, Gopalgonj-8100 Bangladesh', 
        status = 1 
    WHERE branch_code = '1719';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1719', 'Gopalgonj Branch', 'Ibrahim Plaza, 56/1, Batasa Patty, Gopalgonj-8100 Bangladesh', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2808')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jashore Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Municipal Road, Near Chowrasta, Jashore-7400', 
        status = 1 
    WHERE branch_code = '2808';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2808', 'Jashore Branch', 'Municipal Road, Near Chowrasta, Jashore-7400', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2907')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jhenaidah Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Sher-e-Bangla Road,Jhenaidah, Jhenaidah-7300', 
        status = 1 
    WHERE branch_code = '2907';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2907', 'Jhenaidah Branch', 'Sher-e-Bangla Road,Jhenaidah, Jhenaidah-7300', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '275801')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jibannagar Sub Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Iva Tower (1st floor), Changkhali Road, Jibannagar, Chuadanga', 
        status = 1 
    WHERE branch_code = '275801';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('275801', 'Jibannagar Sub Branch', 'Iva Tower (1st floor), Changkhali Road, Jibannagar, Chuadanga', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2998')
BEGIN
    UPDATE branches 
    SET branch_name = 'K.D.A Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = '12, K.D.A. Commercial Area', 
        status = 1 
    WHERE branch_code = '2998';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2998', 'K.D.A Branch', '12, K.D.A. Commercial Area', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '290701')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kaliganj Sub Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Belayat Mansion (1st floor), Modhuganj Sarok, Ward No. 05, Kaligonj Pourashava, PS- Kaliganj, Dist- Jhenaidah', 
        status = 1 
    WHERE branch_code = '290701';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('290701', 'Kaliganj Sub Branch', 'Belayat Mansion (1st floor), Modhuganj Sarok, Ward No. 05, Kaligonj Pourashava, PS- Kaliganj, Dist- Jhenaidah', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '280802')
BEGIN
    UPDATE branches 
    SET branch_name = 'Keshabpur Sub Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Holding No-1699 (1st floor), Main Road, Ward No-04, Keshabpur Pourashava, PS- Keshabpur, Dist- Jashore', 
        status = 1 
    WHERE branch_code = '280802';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('280802', 'Keshabpur Sub Branch', 'Holding No-1699 (1st floor), Main Road, Ward No-04, Keshabpur Pourashava, PS- Keshabpur, Dist- Jashore', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2964')
BEGIN
    UPDATE branches 
    SET branch_name = 'Khalishpur Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = '343,Liberty Super Market, BIDC Road, Khalishpur,', 
        status = 1 
    WHERE branch_code = '2964';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2964', 'Khalishpur Branch', '343,Liberty Super Market, BIDC Road, Khalishpur,', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1200')
BEGIN
    UPDATE branches 
    SET branch_name = 'Khulna Zone', 
        zone_id = '1180', 
        zone_name = 'Khulna Zone', 
        address = '2/A, Sir Iqbal Road, Khulna', 
        status = 1 
    WHERE branch_code = '1200';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1200', 'Khulna Zone', '2/A, Sir Iqbal Road, Khulna', '1180', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2972')
BEGIN
    UPDATE branches 
    SET branch_name = 'Lower Jashore Road Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Lower Jashore Road, Khulna-9100', 
        status = 1 
    WHERE branch_code = '2972';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2972', 'Lower Jashore Road Branch', 'Lower Jashore Road, Khulna-9100', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3053')
BEGIN
    UPDATE branches 
    SET branch_name = 'Magura Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'M.R. Road (College Road)', 
        status = 1 
    WHERE branch_code = '3053';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3053', 'Magura Branch', 'M.R. Road (College Road)', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2527')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mongla Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = '54/1, 1st Floor, Main Road Mongla Port, Mongla', 
        status = 1 
    WHERE branch_code = '2527';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2527', 'Mongla Branch', '54/1, 1st Floor, Main Road Mongla Port, Mongla', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3152')
BEGIN
    UPDATE branches 
    SET branch_name = 'Narail Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Rupganj Bazar, Ratanganj', 
        status = 1 
    WHERE branch_code = '3152';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3152', 'Narail Branch', 'Rupganj Bazar, Ratanganj', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '280801')
BEGIN
    UPDATE branches 
    SET branch_name = 'Navaran Sub Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Khan Mahal (1st floor), Navaran, Burujbagan, Sharsha, Jashore', 
        status = 1 
    WHERE branch_code = '280801';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('280801', 'Navaran Sub Branch', 'Khan Mahal (1st floor), Navaran, Burujbagan, Sharsha, Jashore', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2816')
BEGIN
    UPDATE branches 
    SET branch_name = 'Noapara Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Noapara Bazar, Noapara,  Avoy Nagar, Jessore-7460', 
        status = 1 
    WHERE branch_code = '2816';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2816', 'Noapara Branch', 'Noapara Bazar, Noapara,  Avoy Nagar, Jessore-7460', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0184')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ramdia Bazar Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Hazi Abul Kashem Bhaban (1st floor), Bethuri, Kashiani, Gopalgonj', 
        status = 1 
    WHERE branch_code = '0184';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0184', 'Ramdia Bazar Branch', 'Hazi Abul Kashem Bhaban (1st floor), Bethuri, Kashiani, Gopalgonj', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0202')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sarojganj Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Sarojganj Branch,Sholok Super Market, 1st Floor, Sarojganj Bazar, Shankarchandra Union', 
        status = 1 
    WHERE branch_code = '0202';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0202', 'Sarojganj Branch', 'Sarojganj Branch,Sholok Super Market, 1st Floor, Sarojganj Bazar, Shankarchandra Union', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3338')
BEGIN
    UPDATE branches 
    SET branch_name = 'Satkhira Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = 'Sardar Shoping Complex ( 1st Floor ),   Abul Kashem Road, Old Bus Stand, Satkhira-9400', 
        status = 1 
    WHERE branch_code = '3338';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3338', 'Satkhira Branch', 'Sardar Shoping Complex ( 1st Floor ),   Abul Kashem Road, Old Bus Stand, Satkhira-9400', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2980')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sir Iqbal Road Branch', 
        zone_id = '1200', 
        zone_name = 'Khulna Zone', 
        address = '2/A, Sir Ikbal Road', 
        status = 1 
    WHERE branch_code = '2980';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2980', 'Sir Iqbal Road Branch', '2/A, Sir Ikbal Road', '1200', 'Khulna Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1271')
BEGIN
    UPDATE branches 
    SET branch_name = 'Local Office', 
        zone_id = '1271', 
        zone_name = 'Local Office', 
        address = '129-130, Motijheel C/A, Dhaka-1000', 
        status = 1 
    WHERE branch_code = '1271';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1271', 'Local Office', '129-130, Motijheel C/A, Dhaka-1000', '1271', 'Local Office', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0037')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ashuganj Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Four Star Plaza, Chal Bazar, Sonarampurr, Ashuganj, Brahmanbaria', 
        status = 1 
    WHERE branch_code = '0037';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0037', 'Ashuganj Branch', 'Four Star Plaza, Chal Bazar, Sonarampurr, Ashuganj, Brahmanbaria', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2451')
BEGIN
    UPDATE branches 
    SET branch_name = 'Atia Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Vill-Silimpur, Dag No. SA-206, BS-167, Khatian No . SA-127, BS-157, Mouza-Pirojpur,  PS-Delduar', 
        status = 1 
    WHERE branch_code = '2451';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2451', 'Atia Branch', 'Vill-Silimpur, Dag No. SA-206, BS-167, Khatian No . SA-127, BS-157, Mouza-Pirojpur,  PS-Delduar', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1834')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bhagalpur Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Jahurul Islam Medical College & Hospital Campus,  Bhagalpur,Bajitpur, Kishoregonj-2326', 
        status = 1 
    WHERE branch_code = '1834';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1834', 'Bhagalpur Branch', 'Jahurul Islam Medical College & Hospital Campus,  Bhagalpur,Bajitpur, Kishoregonj-2326', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1800')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bhairab Bazar Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = '131 Tinpatty ( 1st Floor ), P.O.-Bhairab Bazar P.S.-Bhairab Bazar, Kishoreganj-2350', 
        status = 1 
    WHERE branch_code = '1800';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1800', 'Bhairab Bazar Branch', '131 Tinpatty ( 1st Floor ), P.O.-Bhairab Bazar P.S.-Bhairab Bazar, Kishoreganj-2350', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0702')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bhaluka Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Roy Marker (1st floor), Panchrastar More, Bazar Road, Bhaluka, Mymensingh', 
        status = 1 
    WHERE branch_code = '0702';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0702', 'Bhaluka Branch', 'Roy Marker (1st floor), Panchrastar More, Bazar Road, Bhaluka, Mymensingh', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0701')
BEGIN
    UPDATE branches 
    SET branch_name = 'Charpara Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Abdullah Complex, 1st Floor, 12 No. Purohitpara,', 
        status = 1 
    WHERE branch_code = '0701';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0701', 'Charpara Branch', 'Abdullah Complex, 1st Floor, 12 No. Purohitpara,', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '228702')
BEGIN
    UPDATE branches 
    SET branch_name = 'Durgapur Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = '218, Suborna Plaza (1st Floor), Moddhobazar Main Road, Durgapur, Netrokona', 
        status = 1 
    WHERE branch_code = '228702';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('228702', 'Durgapur Sub Branch', '218, Suborna Plaza (1st Floor), Moddhobazar Main Road, Durgapur, Netrokona', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '246902')
BEGIN
    UPDATE branches 
    SET branch_name = 'Elenga Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Mannan sikder Plaza (1st floor), Bazar Road, Elenga, Kalihati, Tangail', 
        status = 1 
    WHERE branch_code = '246902';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('246902', 'Elenga Sub Branch', 'Mannan sikder Plaza (1st floor), Bazar Road, Elenga, Kalihati, Tangail', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2071')
BEGIN
    UPDATE branches 
    SET branch_name = 'Haluaghat Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Uttar Bazar , Haluaghat Mymensingh', 
        status = 1 
    WHERE branch_code = '2071';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2071', 'Haluaghat Branch', 'Uttar Bazar , Haluaghat Mymensingh', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '206302')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ishwarganj Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Bocha Babu Complex (1st Floor), Holding-0185-00, Main Road, Ward No-1, Ishwarganj Pourashava, PS- Ishwarganj, Mymensingh', 
        status = 1 
    WHERE branch_code = '206302';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('206302', 'Ishwarganj Sub Branch', 'Bocha Babu Complex (1st Floor), Holding-0185-00, Main Road, Ward No-1, Ishwarganj Pourashava, PS- Ishwarganj, Mymensingh', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1750')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jamalpur Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Munir Mansion (1st Floor),  Medical Road,', 
        status = 1 
    WHERE branch_code = '1750';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1750', 'Jamalpur Branch', 'Munir Mansion (1st Floor),  Medical Road,', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '228701')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kalmakanda Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Chandan Plaza (1st floor), Kalmakanda Bazar, Netrokona', 
        status = 1 
    WHERE branch_code = '228701';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('228701', 'Kalmakanda Sub Branch', 'Chandan Plaza (1st floor), Kalmakanda Bazar, Netrokona', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0181')
BEGIN
    UPDATE branches 
    SET branch_name = 'Karimganj Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Hasna Plaza (1st Floor) Karimganj Bazar, Karimganj,', 
        status = 1 
    WHERE branch_code = '0181';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0181', 'Karimganj Branch', 'Hasna Plaza (1st Floor) Karimganj Bazar, Karimganj,', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0179')
BEGIN
    UPDATE branches 
    SET branch_name = 'Katiadi Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'A.K.M Jaman Plaza, Holding No. 209/1,Betal Road Katiadi Pourasava', 
        status = 1 
    WHERE branch_code = '0179';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0179', 'Katiadi Branch', 'A.K.M Jaman Plaza, Holding No. 209/1,Betal Road Katiadi Pourasava', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1826')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kishoregonj Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Shaha Bhaban, Holding No-567, Ward No-6, Kishoregonj pourashava, Kaporpatty, Bara Bazar,', 
        status = 1 
    WHERE branch_code = '1826';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1826', 'Kishoregonj Branch', 'Shaha Bhaban, Holding No-567, Ward No-6, Kishoregonj pourashava, Kaporpatty, Bara Bazar,', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '183401')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kuliarchar Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Lal Chan Chairman  Super Market (1st floor), Holding No-2340, Station Road, Ward No-03, Kishorgonj', 
        status = 1 
    WHERE branch_code = '183401';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('183401', 'Kuliarchar Sub Branch', 'Lal Chan Chairman  Super Market (1st floor), Holding No-2340, Station Road, Ward No-03, Kishorgonj', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '246901')
BEGIN
    UPDATE branches 
    SET branch_name = 'Madhupur Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'BR Complex Bhaban (1st floor), 1528/4, Mymensingh Road, Madhupur, Tangail', 
        status = 1 
    WHERE branch_code = '246901';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('246901', 'Madhupur Sub Branch', 'BR Complex Bhaban (1st floor), 1528/4, Mymensingh Road, Madhupur, Tangail', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0173')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mothkhola Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'RFS Mothkhola Plaza, Mothkhola Bazar Mothkhola', 
        status = 1 
    WHERE branch_code = '0173';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0173', 'Mothkhola Branch', 'RFS Mothkhola Plaza, Mothkhola Bazar Mothkhola', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '206303')
BEGIN
    UPDATE branches 
    SET branch_name = 'Muktagacha Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = '702, Moharaza Road, Mukatagacha-2210, Mymensingh', 
        status = 1 
    WHERE branch_code = '206303';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('206303', 'Muktagacha Sub Branch', '702, Moharaza Road, Mukatagacha-2210, Mymensingh', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2063')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mymensingh Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = '41/A, Chota Bazar(1st Floor)', 
        status = 1 
    WHERE branch_code = '2063';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2063', 'Mymensingh Branch', '41/A, Chota Bazar(1st Floor)', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '6000')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mymensingh Zone', 
        zone_id = '1180', 
        zone_name = 'Mymensingh Zone', 
        address = '41/A, Chota Bazar, Mymensingh', 
        status = 1 
    WHERE branch_code = '6000';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('6000', 'Mymensingh Zone', '41/A, Chota Bazar, Mymensingh', '1180', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2287')
BEGIN
    UPDATE branches 
    SET branch_name = 'Netrokona Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Bhuiyan Plaza (1st Floor), Bara Bazar, Netrokona Paurashava', 
        status = 1 
    WHERE branch_code = '2287';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2287', 'Netrokona Branch', 'Bhuiyan Plaza (1st Floor), Bara Bazar, Netrokona Paurashava', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2402')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sherpur Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'SHAHID BULBUL SARAK, MUNSHI BAZAAR, SHERPUR TOWN, SHERPUR SADAR,', 
        status = 1 
    WHERE branch_code = '2402';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2402', 'Sherpur Branch', 'SHAHID BULBUL SARAK, MUNSHI BAZAAR, SHERPUR TOWN, SHERPUR SADAR,', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2469')
BEGIN
    UPDATE branches 
    SET branch_name = 'Tangail Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Kanak Super Market (1st Floor),  Old Adalat Road,Tangail-1900', 
        status = 1 
    WHERE branch_code = '2469';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2469', 'Tangail Branch', 'Kanak Super Market (1st Floor),  Old Adalat Road,Tangail-1900', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '206301')
BEGIN
    UPDATE branches 
    SET branch_name = 'Trishal Sub Branch', 
        zone_id = '6000', 
        zone_name = 'Mymensingh Zone', 
        address = 'Aftab Mension, Gohatta Moor, Porabari Road, Trishal, Mymensngh', 
        status = 1 
    WHERE branch_code = '206301';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('206301', 'Trishal Sub Branch', 'Aftab Mension, Gohatta Moor, Porabari Road, Trishal, Mymensngh', '6000', 'Mymensingh Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0185')
BEGIN
    UPDATE branches 
    SET branch_name = 'Araihazar Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Bhai Bhai Hazi Super Marker (1st Floor), Holding 377, Araihazar, Narayanganj', 
        status = 1 
    WHERE branch_code = '0185';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0185', 'Araihazar Branch', 'Bhai Bhai Hazi Super Marker (1st Floor), Holding 377, Araihazar, Narayanganj', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '222001')
BEGIN
    UPDATE branches 
    SET branch_name = 'Belabo Sub Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Abbas Ali Market, Belabo Bazar, Belabo, Narsingdi', 
        status = 1 
    WHERE branch_code = '222001';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('222001', 'Belabo Sub Branch', 'Abbas Ali Market, Belabo Bazar, Belabo, Narsingdi', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2139')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bhulta Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Rupganj, Bhulta, Narayanganj', 
        status = 1 
    WHERE branch_code = '2139';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2139', 'Bhulta Branch', 'Rupganj, Bhulta, Narayanganj', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2147')
BEGIN
    UPDATE branches 
    SET branch_name = 'D.I.T Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Wali Super Market,73/1, B. B.  Road,Narayanganj-1400', 
        status = 1 
    WHERE branch_code = '2147';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2147', 'D.I.T Branch', 'Wali Super Market,73/1, B. B.  Road,Narayanganj-1400', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2212')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ghorasal Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Ghorasal Bazar, PO-Ghorasal,PS-Palash', 
        status = 1 
    WHERE branch_code = '2212';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2212', 'Ghorasal Branch', 'Ghorasal Bazar, PO-Ghorasal,PS-Palash', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0170')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ichhapura Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Ichhapura Chowrasta, Union: Ichhapura', 
        status = 1 
    WHERE branch_code = '0170';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0170', 'Ichhapura Branch', 'Ichhapura Chowrasta, Union: Ichhapura', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '211301')
BEGIN
    UPDATE branches 
    SET branch_name = 'Madanpur Sub Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Anas Bhaban (1st floor), 22, Narayangonj City Corporation, Bander, Narayangonj', 
        status = 1 
    WHERE branch_code = '211301';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('211301', 'Madanpur Sub Branch', 'Anas Bhaban (1st floor), 22, Narayangonj City Corporation, Bander, Narayangonj', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2246')
BEGIN
    UPDATE branches 
    SET branch_name = 'Madhabdi Bazar Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'P.O.: Madhabdi Bazar', 
        status = 1 
    WHERE branch_code = '2246';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2246', 'Madhabdi Bazar Branch', 'P.O.: Madhabdi Bazar', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2006')
BEGIN
    UPDATE branches 
    SET branch_name = 'Munshiganj Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Munshiganj Plaza(1st Floor), Old Kachari Road', 
        status = 1 
    WHERE branch_code = '2006';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2006', 'Munshiganj Branch', 'Munshiganj Plaza(1st Floor), Old Kachari Road', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2154')
BEGIN
    UPDATE branches 
    SET branch_name = 'Narayanganj Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Uttara Bank Bhaban 131/34, Bangabandhu Road', 
        status = 1 
    WHERE branch_code = '2154';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2154', 'Narayanganj Branch', 'Uttara Bank Bhaban 131/34, Bangabandhu Road', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '8000')
BEGIN
    UPDATE branches 
    SET branch_name = 'Narayanganj Zone', 
        zone_id = '1180', 
        zone_name = 'Narayanganj Zone', 
        address = '131/34 Bangabandhu Road, Narayanganj', 
        status = 1 
    WHERE branch_code = '8000';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('8000', 'Narayanganj Zone', '131/34 Bangabandhu Road, Narayanganj', '1180', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2220')
BEGIN
    UPDATE branches 
    SET branch_name = 'Narsingdi Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Shashi Plaza (1st Floor), 138, C & B Road', 
        status = 1 
    WHERE branch_code = '2220';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2220', 'Narsingdi Branch', 'Shashi Plaza (1st Floor), 138, C & B Road', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2162')
BEGIN
    UPDATE branches 
    SET branch_name = 'Netaiganj Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = '214, B.K. Road, Netaiganj, Narayanganj', 
        status = 1 
    WHERE branch_code = '2162';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2162', 'Netaiganj Branch', '214, B.K. Road, Netaiganj, Narayanganj', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1149')
BEGIN
    UPDATE branches 
    SET branch_name = 'Postagola Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = '16/1, New Jurain, buriganga Setu market, Shyampur', 
        status = 1 
    WHERE branch_code = '1149';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1149', 'Postagola Branch', '16/1, New Jurain, buriganga Setu market, Shyampur', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2014')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rekabi Bazar Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Abdul Ali Super Market Union and P.O. Panchashar', 
        status = 1 
    WHERE branch_code = '2014';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2014', 'Rekabi Bazar Branch', 'Abdul Ali Super Market Union and P.O. Panchashar', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2238')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sarkarkhana Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'Ghorasal, P.O. Sarkarkhana,  P.S. Palash, District: Narsingdi-1611', 
        status = 1 
    WHERE branch_code = '2238';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2238', 'Sarkarkhana Branch', 'Ghorasal, P.O. Sarkarkhana,  P.S. Palash, District: Narsingdi-1611', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2113')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sonargaon Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = 'P.O.-Bara Nagar,Sonargaon, Narayanganj-1400', 
        status = 1 
    WHERE branch_code = '2113';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2113', 'Sonargaon Branch', 'P.O.-Bara Nagar,Sonargaon, Narayanganj-1400', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '2170')
BEGIN
    UPDATE branches 
    SET branch_name = 'Tan Bazar Branch', 
        zone_id = '8000', 
        zone_name = 'Narayanganj Zone', 
        address = '16.2,S.M.Maleh Road ,Tan Bazar Narayangonj-1400', 
        status = 1 
    WHERE branch_code = '2170';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('2170', 'Tan Bazar Branch', '16.2,S.M.Maleh Road ,Tan Bazar Narayangonj-1400', '8000', 'Narayanganj Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '391301')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ataikula Sub Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Abdul Aziz Super Market, 1st Floor, Ataikula Bazar, Raghunathpur, Pabna-6601', 
        status = 1 
    WHERE branch_code = '391301';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('391301', 'Ataikula Sub Branch', 'Abdul Aziz Super Market, 1st Floor, Ataikula Bazar, Raghunathpur, Pabna-6601', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '391303')
BEGIN
    UPDATE branches 
    SET branch_name = 'Atghoria Sub Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = '367/382, Al Helal Super Market (1st floor), Chatmohor Road, Atghoria, Pabna', 
        status = 1 
    WHERE branch_code = '391303';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('391303', 'Atghoria Sub Branch', '367/382, Al Helal Super Market (1st floor), Chatmohor Road, Atghoria, Pabna', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '371501')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bagha Sub Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Niyat Ali Super Market,H# 0439, Bagha, Rajshahi', 
        status = 1 
    WHERE branch_code = '371501';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('371501', 'Bagha Sub Branch', 'Niyat Ali Super Market,H# 0439, Bagha, Rajshahi', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0303')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bhangura Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Mondol Plaza, Holding No. 263, College Road, Ward No. 8, Bhangura Pourasava,', 
        status = 1 
    WHERE branch_code = '0303';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0303', 'Bhangura Branch', 'Mondol Plaza, Holding No. 263, College Road, Ward No. 8, Bhangura Pourasava,', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3707')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bonpara Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'P.O: Haroa, P.S: Baraigram', 
        status = 1 
    WHERE branch_code = '3707';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3707', 'Bonpara Branch', 'P.O: Haroa, P.S: Baraigram', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0301')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chanchkoir Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'SB Complex, H# 2780, Old Busstand,  Chowrasta Mor, Chanchkoir, Gurudaspur,', 
        status = 1 
    WHERE branch_code = '0301';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0301', 'Chanchkoir Branch', 'SB Complex, H# 2780, Old Busstand,  Chowrasta Mor, Chanchkoir, Gurudaspur,', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3814')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chapainawabgonj Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'P.O: Chapainawbganj, Dist: Chapainawabgonj', 
        status = 1 
    WHERE branch_code = '3814';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3814', 'Chapainawabgonj Branch', 'P.O: Chapainawbganj, Dist: Chapainawabgonj', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3905')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ishwardi Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Rashid Mansion (1st Floor) Isurdi Main Road,P.O.-Isurdi, Pabna', 
        status = 1 
    WHERE branch_code = '3905';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3905', 'Ishwardi Branch', 'Rashid Mansion (1st Floor) Isurdi Main Road,P.O.-Isurdi, Pabna', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3822')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kansat Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'P.O.: Kansat, P.S.: Shibganj', 
        status = 1 
    WHERE branch_code = '3822';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3822', 'Kansat Branch', 'P.O.: Kansat, P.S.: Shibganj', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0304')
BEGIN
    UPDATE branches 
    SET branch_name = 'Keshorhat Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'KESHORHAT BAZAR', 
        status = 1 
    WHERE branch_code = '0304';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0304', 'Keshorhat Branch', 'KESHORHAT BAZAR', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3020')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kushtia Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'First Floor, H# 1258, 27 N.S.Road,  Ward# 2, Kushtia Pourashava,', 
        status = 1 
    WHERE branch_code = '3020';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3020', 'Kushtia Branch', 'First Floor, H# 1258, 27 N.S.Road,  Ward# 2, Kushtia Pourashava,', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3715')
BEGIN
    UPDATE branches 
    SET branch_name = 'Lalpur Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Kafiluddin Market ( 1st Floor ), Trimohini More,  P.O.-Lalpur, P.S. Lalpur, Natore,', 
        status = 1 
    WHERE branch_code = '3715';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3715', 'Lalpur Branch', 'Kafiluddin Market ( 1st Floor ), Trimohini More,  P.O.-Lalpur, P.S. Lalpur, Natore,', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3988')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mahisalbari Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'P.O.: Mahisal Bari, P.S.: Godagari', 
        status = 1 
    WHERE branch_code = '3988';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3988', 'Mahisalbari Branch', 'P.O.: Mahisal Bari, P.S.: Godagari', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3103')
BEGIN
    UPDATE branches 
    SET branch_name = 'Meherpur Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Main Road, 336/2 Hotel Bazar ( 1st Floor ),  P.O. & P.S. - Meherpur, Meherpur-7100', 
        status = 1 
    WHERE branch_code = '3103';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3103', 'Meherpur Branch', 'Main Road, 336/2 Hotel Bazar ( 1st Floor ),  P.O. & P.S. - Meherpur, Meherpur-7100', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3723')
BEGIN
    UPDATE branches 
    SET branch_name = 'Natore Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'P.O.: Kanaikhali', 
        status = 1 
    WHERE branch_code = '3723';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3723', 'Natore Branch', 'P.O.: Kanaikhali', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4002')
BEGIN
    UPDATE branches 
    SET branch_name = 'New Market Branch (Rajshahi)', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Gaushia Market, Sultanabad , P.O: Ghoramara,  P.S : Boalia, Dist : Rajshahi-6100', 
        status = 1 
    WHERE branch_code = '4002';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4002', 'New Market Branch (Rajshahi)', 'Gaushia Market, Sultanabad , P.O: Ghoramara,  P.S : Boalia, Dist : Rajshahi-6100', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3913')
BEGIN
    UPDATE branches 
    SET branch_name = 'Pabna Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Sonapatty, P.O.-Pabna', 
        status = 1 
    WHERE branch_code = '3913';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3913', 'Pabna Branch', 'Sonapatty, P.O.-Pabna', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '302001')
BEGIN
    UPDATE branches 
    SET branch_name = 'Poradaha Sub Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Katdah, Poradaha, Mirpur, Kushtia', 
        status = 1 
    WHERE branch_code = '302001';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('302001', 'Poradaha Sub Branch', 'Katdah, Poradaha, Mirpur, Kushtia', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '3970')
BEGIN
    UPDATE branches 
    SET branch_name = 'Puthia Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Raihan Clinik, P.O.: Puthia', 
        status = 1 
    WHERE branch_code = '3970';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('3970', 'Puthia Branch', 'Raihan Clinik, P.O.: Puthia', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1400')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rajshahi Zone', 
        zone_id = '1180', 
        zone_name = 'Rajshahi Zone', 
        address = 'Al-Hasib Plaza, Shaheb Bazar, Boalia, Rajshahi', 
        status = 1 
    WHERE branch_code = '1400';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1400', 'Rajshahi Zone', 'Al-Hasib Plaza, Shaheb Bazar, Boalia, Rajshahi', '1180', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4028')
BEGIN
    UPDATE branches 
    SET branch_name = 'Rani Bazar Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'P.O.: Ghoramara, P.S.: Boalia', 
        status = 1 
    WHERE branch_code = '4028';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4028', 'Rani Bazar Branch', 'P.O.: Ghoramara, P.S.: Boalia', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '4010')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shaheb Bazar Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'H-75, W#-12, Al-Hasib Plaza (1st Floor), Shaheb Bazar, Ganak Para, Ghoramara, Boalia', 
        status = 1 
    WHERE branch_code = '4010';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('4010', 'Shaheb Bazar Branch', 'H-75, W#-12, Al-Hasib Plaza (1st Floor), Shaheb Bazar, Ganak Para, Ghoramara, Boalia', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '391302')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sujanagar Sub Branch', 
        zone_id = '1400', 
        zone_name = 'Rajshahi Zone', 
        address = 'Raja-Badsha Complex (1st floor), Holding No-323/03, Ward No-03, Sujanagar, Pabna', 
        status = 1 
    WHERE branch_code = '391302';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('391302', 'Sujanagar Sub Branch', 'Raja-Badsha Complex (1st floor), Holding No-323/03, Ward No-03, Sujanagar, Pabna', '1400', 'Rajshahi Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0869')
BEGIN
    UPDATE branches 
    SET branch_name = 'Ambarkhana Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Eastern Plaza (1st Floor), Airport Road, Ambarkhana', 
        status = 1 
    WHERE branch_code = '0869';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0869', 'Ambarkhana Branch', 'Eastern Plaza (1st Floor), Airport Road, Ambarkhana', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '047101')
BEGIN
    UPDATE branches 
    SET branch_name = 'Baniachong Sub Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Mokka Tower (1st floor), Baniachong, Sagardighi, Habiganj', 
        status = 1 
    WHERE branch_code = '047101';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('047101', 'Baniachong Sub Branch', 'Mokka Tower (1st floor), Baniachong, Sagardighi, Habiganj', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0604')
BEGIN
    UPDATE branches 
    SET branch_name = 'Barlekha Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Hazi Memorial Market (1st Floor), Modda Bazar, Baralekha,', 
        status = 1 
    WHERE branch_code = '0604';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0604', 'Barlekha Branch', 'Hazi Memorial Market (1st Floor), Modda Bazar, Baralekha,', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0778')
BEGIN
    UPDATE branches 
    SET branch_name = 'Beani Bazar Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Shapla Mansion (1st Floor), Beanibazar', 
        status = 1 
    WHERE branch_code = '0778';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0778', 'Beani Bazar Branch', 'Shapla Mansion (1st Floor), Beanibazar', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0786')
BEGIN
    UPDATE branches 
    SET branch_name = 'Bishwanath Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Latifullah Market (1st Floor) Bishwanath  Puranabazar,Jagannathpur Road, Bishwanath', 
        status = 1 
    WHERE branch_code = '0786';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0786', 'Bishwanath Branch', 'Latifullah Market (1st Floor) Bishwanath  Puranabazar,Jagannathpur Road, Bishwanath', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0752')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chhatak Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Mehtaj Shopping City (1st Floor), Gilrs High School Road, Chhatak', 
        status = 1 
    WHERE branch_code = '0752';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0752', 'Chhatak Branch', 'Mehtaj Shopping City (1st Floor), Gilrs High School Road, Chhatak', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0502')
BEGIN
    UPDATE branches 
    SET branch_name = 'Chunarughat Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Habiganj', 
        status = 1 
    WHERE branch_code = '0502';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0502', 'Chunarughat Branch', 'Habiganj', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0893')
BEGIN
    UPDATE branches 
    SET branch_name = 'Companigonj Branch (Sylhet)', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Companyganj, Sylhet', 
        status = 1 
    WHERE branch_code = '0893';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0893', 'Companigonj Branch (Sylhet)', 'Companyganj, Sylhet', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0794')
BEGIN
    UPDATE branches 
    SET branch_name = 'Dhaka Dakshin Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Ali Market and Oli Bhaban (1st Floor) Dhakadakshin Bazar, Golapganj', 
        status = 1 
    WHERE branch_code = '0794';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0794', 'Dhaka Dakshin Branch', 'Ali Market and Oli Bhaban (1st Floor) Dhakadakshin Bazar, Golapganj', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0802')
BEGIN
    UPDATE branches 
    SET branch_name = 'Fenchuganj Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'A Sattar Shopping Complex (1st Floor), Thana Road, Fenchuganj', 
        status = 1 
    WHERE branch_code = '0802';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0802', 'Fenchuganj Branch', 'A Sattar Shopping Complex (1st Floor), Thana Road, Fenchuganj', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0810')
BEGIN
    UPDATE branches 
    SET branch_name = 'Goala Bazar Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Umpara Bhaban (1st Flooe), P.O.: Goala Bazar P.S.: Osmaninagar', 
        status = 1 
    WHERE branch_code = '0810';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0810', 'Goala Bazar Branch', 'Umpara Bhaban (1st Flooe), P.O.: Goala Bazar P.S.: Osmaninagar', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0471')
BEGIN
    UPDATE branches 
    SET branch_name = 'Habiganj Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Commercial Road( Post Office Road) Habiganj', 
        status = 1 
    WHERE branch_code = '0471';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0471', 'Habiganj Branch', 'Commercial Road( Post Office Road) Habiganj', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0737')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jagannathpur Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Habibur Mansion (1st Floor), Chilaura Point Jogannathpur', 
        status = 1 
    WHERE branch_code = '0737';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0737', 'Jagannathpur Branch', 'Habibur Mansion (1st Floor), Chilaura Point Jogannathpur', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0501')
BEGIN
    UPDATE branches 
    SET branch_name = 'Jaintapur Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'A.K. Tower, Union- Nizpat P.O. & P.S.- Jaintapur, Sylhet.', 
        status = 1 
    WHERE branch_code = '0501';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0501', 'Jaintapur Branch', 'A.K. Tower, Union- Nizpat P.O. & P.S.- Jaintapur, Sylhet.', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0885')
BEGIN
    UPDATE branches 
    SET branch_name = 'Kulaura Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'M.R.H. Shopping City (1st Floor), Dhaka-Sylhet Main Road, P.S./P.O.: Kulaura', 
        status = 1 
    WHERE branch_code = '0885';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0885', 'Kulaura Branch', 'M.R.H. Shopping City (1st Floor), Dhaka-Sylhet Main Road, P.S./P.O.: Kulaura', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0836')
BEGIN
    UPDATE branches 
    SET branch_name = 'Laldighirpar Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Ali Biponi (1st Floor), Ladighirpar', 
        status = 1 
    WHERE branch_code = '0836';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0836', 'Laldighirpar Branch', 'Ali Biponi (1st Floor), Ladighirpar', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0489')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mirpur Bazar Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Gani Jahan Complex(1st Floor), Mirpur Bazar, Bahubal', 
        status = 1 
    WHERE branch_code = '0489';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0489', 'Mirpur Bazar Branch', 'Gani Jahan Complex(1st Floor), Mirpur Bazar, Bahubal', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0596')
BEGIN
    UPDATE branches 
    SET branch_name = 'Mostafapur Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Vision Complex (1st Floor), Sreemangal Road, P.O.: Moulvibazar, P.S.: Moulvibazar.', 
        status = 1 
    WHERE branch_code = '0596';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0596', 'Mostafapur Branch', 'Vision Complex (1st Floor), Sreemangal Road, P.O.: Moulvibazar, P.S.: Moulvibazar.', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0570')
BEGIN
    UPDATE branches 
    SET branch_name = 'Moulvibazar Branch (Sylhet)', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Western Plaza(1st Florr), Central Road', 
        status = 1 
    WHERE branch_code = '0570';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0570', 'Moulvibazar Branch (Sylhet)', 'Western Plaza(1st Florr), Central Road', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0497')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nabiganj Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Al-Hadi Plaza, Osmani Road, Nabiganj', 
        status = 1 
    WHERE branch_code = '0497';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0497', 'Nabiganj Branch', 'Al-Hadi Plaza, Osmani Road, Nabiganj', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0844')
BEGIN
    UPDATE branches 
    SET branch_name = 'Nazir Bazar Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Juber Mansion (1st Floor), P.O.: Nazir Bazar P.S.: South Surma', 
        status = 1 
    WHERE branch_code = '0844';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0844', 'Nazir Bazar Branch', 'Juber Mansion (1st Floor), P.O.: Nazir Bazar P.S.: South Surma', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0877')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shahjalal Uposhahar Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Nahar Shopping Complex (1st Floor), 2443, Subhanighat Point, Sylhet Sadar', 
        status = 1 
    WHERE branch_code = '0877';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0877', 'Shahjalal Uposhahar Branch', 'Nahar Shopping Complex (1st Floor), 2443, Subhanighat Point, Sylhet Sadar', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '057001')
BEGIN
    UPDATE branches 
    SET branch_name = 'Shamshernagar Sub branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'S. S. R Plaza (1st Floor), Vill-Shamshernagar, PS-Kamolganj, Moulvibazar', 
        status = 1 
    WHERE branch_code = '057001';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('057001', 'Shamshernagar Sub branch', 'S. S. R Plaza (1st Floor), Vill-Shamshernagar, PS-Kamolganj, Moulvibazar', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0588')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sreemangal Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Rashid Market (1st Floor), Station Road, Chowmuhana, Sreemangal', 
        status = 1 
    WHERE branch_code = '0588';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0588', 'Sreemangal Branch', 'Rashid Market (1st Floor), Station Road, Chowmuhana, Sreemangal', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0745')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sunamganj Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Hotel Palace, Holding No.0717-00,  Station Road (Major Ikbal Road),', 
        status = 1 
    WHERE branch_code = '0745';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0745', 'Sunamganj Branch', 'Hotel Palace, Holding No.0717-00,  Station Road (Major Ikbal Road),', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '0851')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sylhet Branch', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Shahir Plaza (1st Floor), East Zindabazar', 
        status = 1 
    WHERE branch_code = '0851';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('0851', 'Sylhet Branch', 'Shahir Plaza (1st Floor), East Zindabazar', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END
IF EXISTS (SELECT 1 FROM branches WHERE branch_code = '1100')
BEGIN
    UPDATE branches 
    SET branch_name = 'Sylhet Zone', 
        zone_id = '1100', 
        zone_name = 'Sylhet Zone', 
        address = 'Shahir Plaza, East Zindabazar, Sylhet', 
        status = 1 
    WHERE branch_code = '1100';
END
ELSE
BEGIN
    INSERT INTO branches (branch_code, branch_name, address, zone_id, zone_name, status, created_at)
    VALUES ('1100', 'Sylhet Zone', 'Shahir Plaza, East Zindabazar, Sylhet', '1100', 'Sylhet Zone', 1, SYSUTCDATETIME());
END