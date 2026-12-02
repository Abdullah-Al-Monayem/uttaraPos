package com.uttarabank.bqrmerchantacquisition.branch.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.branch.dto.*;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.domain.zone.Zone;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.zone.repository.ZoneRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BranchManagementService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final ZoneRepository zoneRepository;
    private final com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService;

    public BranchManagementService(BranchRepository branchRepository,
                                   UserRepository userRepository,
                                   ApplicationRepository applicationRepository,
                                   ZoneRepository zoneRepository,
                                   com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService) {
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.zoneRepository = zoneRepository;
        this.auditService = auditService;
    }

    private String getCurrentActor() {
        try {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                return auth.getName();
            }
        } catch (Exception ignored) {}
        return "SYSTEM";
    }

    @Transactional(readOnly = true)
    public List<BranchResponseDto> getAllBranches() {
        List<User> allUsers = userRepository.findAll();
        Map<Long, Long> branchUserCounts = allUsers.stream()
                .filter(u -> u.getBranch() != null)
                .collect(Collectors.groupingBy(u -> u.getBranch().getId(), Collectors.counting()));

        return branchRepository.findAll().stream()
                .map(branch -> mapToDto(branch, branchUserCounts.getOrDefault(branch.getId(), 0L)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BranchResponseDto getBranchById(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found with ID: " + id));
        long userCount = userRepository.countByBranchId(id);
        return mapToDto(branch, userCount);
    }

    @Transactional(readOnly = true)
    public List<BranchAssignedUserDto> getAssignedUsers(Long branchId) {
        return userRepository.findAll().stream()
                .filter(u -> u.getBranch() != null && branchId.equals(u.getBranch().getId()))
                .map(u -> BranchAssignedUserDto.builder()
                        .id(u.getId())
                        .employeeId(u.getEmployeeId())
                        .fullName(u.getFullName())
                        .roleName(u.getRole() != null ? u.getRole().getName() : "—")
                        .enabled(u.isEnabled())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public void createBranch(BranchFormDto dto) {
        String code = dto.getBranchCode().trim();
        if (branchRepository.existsByBranchCode(code)) {
            throw new IllegalArgumentException("Branch Code '" + code + "' already exists.");
        }

        String zoneName = dto.getZoneName();
        if (dto.getZoneId() != null && !dto.getZoneId().isBlank()) {
            Zone zone = zoneRepository.findByZoneCode(dto.getZoneId().trim()).orElse(null);
            if (zone != null) {
                zoneName = zone.getZoneName();
            }
        }

        Branch branch = Branch.builder()
                .branchCode(code)
                .branchName(dto.getBranchName().trim())
                .zoneId(dto.getZoneId() != null ? dto.getZoneId().trim() : null)
                .zoneName(zoneName)
                .routingNumber(dto.getRoutingNumber() != null ? dto.getRoutingNumber().trim() : null)
                .district(dto.getDistrict() != null ? dto.getDistrict().trim() : null)
                .address(dto.getAddress() != null ? dto.getAddress().trim() : "")
                .phone(dto.getPhone() != null ? dto.getPhone().trim() : null)
                .email(dto.getEmail() != null ? dto.getEmail().trim() : null)
                .status(dto.isStatus())
                .build();

        branchRepository.save(branch);

        auditService.log(getCurrentActor(), "BRANCH_CREATE", "Branch", branch.getBranchCode(),
                "Created branch '" + branch.getBranchName() + "' [Code: " + branch.getBranchCode() + "]");
    }

    @Transactional
    public void updateBranch(Long id, BranchFormDto dto) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found with ID: " + id));

        String code = dto.getBranchCode().trim();
        if (!branch.getBranchCode().equalsIgnoreCase(code) && branchRepository.existsByBranchCode(code)) {
            throw new IllegalArgumentException("Branch Code '" + code + "' already exists.");
        }

        String zoneName = dto.getZoneName();
        if (dto.getZoneId() != null && !dto.getZoneId().isBlank()) {
            Zone zone = zoneRepository.findByZoneCode(dto.getZoneId().trim()).orElse(null);
            if (zone != null) {
                zoneName = zone.getZoneName();
            }
        }

        branch.setBranchCode(code);
        branch.setBranchName(dto.getBranchName().trim());
        branch.setZoneId(dto.getZoneId() != null ? dto.getZoneId().trim() : null);
        branch.setZoneName(zoneName);
        branch.setRoutingNumber(dto.getRoutingNumber() != null ? dto.getRoutingNumber().trim() : null);
        branch.setDistrict(dto.getDistrict() != null ? dto.getDistrict().trim() : null);
        branch.setAddress(dto.getAddress() != null ? dto.getAddress().trim() : "");
        branch.setPhone(dto.getPhone() != null ? dto.getPhone().trim() : null);
        branch.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        branch.setStatus(dto.isStatus());

        branchRepository.save(branch);

        auditService.log(getCurrentActor(), "BRANCH_UPDATE", "Branch", branch.getBranchCode(),
                "Updated branch information for '" + branch.getBranchName() + "' [Code: " + branch.getBranchCode() + "]");
    }

    @Transactional
    public boolean toggleBranchStatus(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found with ID: " + id));

        boolean newStatus = !branch.isStatus();
        branch.setStatus(newStatus);
        branchRepository.save(branch);

        String action = newStatus ? "BRANCH_ACTIVATE" : "BRANCH_DEACTIVATE";
        auditService.log(getCurrentActor(), action, "Branch", branch.getBranchCode(),
                "Toggled branch '" + branch.getBranchName() + "' status to " + (newStatus ? "Active" : "Inactive"));

        return newStatus;
    }

    @Transactional
    public void deleteBranch(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found with ID: " + id));

        long assignedUsers = userRepository.countByBranchId(id);
        if (assignedUsers > 0) {
            throw new IllegalStateException("Cannot delete branch '" + branch.getBranchName() + " [" + branch.getBranchCode() + "]' because " + assignedUsers + " user(s) are currently assigned to it.");
        }

        long applicationsCount = applicationRepository.countByBranchId(id);
        if (applicationsCount > 0) {
            throw new IllegalStateException("Cannot delete branch '" + branch.getBranchName() + " [" + branch.getBranchCode() + "]' because " + applicationsCount + " application(s) are linked to it.");
        }

        branchRepository.deleteByIdDirect(id);

        auditService.log(getCurrentActor(), "BRANCH_DELETE", "Branch", branch.getBranchCode(),
                "Deleted branch '" + branch.getBranchName() + "' [Code: " + branch.getBranchCode() + "]");
    }

    @Transactional
    public int bulkUpdateStatus(List<Long> branchIds, boolean status) {
        if (branchIds == null || branchIds.isEmpty()) return 0;
        List<Branch> branches = branchRepository.findAllById(branchIds);
        branches.forEach(b -> b.setStatus(status));
        branchRepository.saveAll(branches);

        String action = status ? "BRANCH_BULK_ACTIVATE" : "BRANCH_BULK_DEACTIVATE";
        auditService.log(getCurrentActor(), action, "Branch", "BULK",
                "Bulk updated " + branches.size() + " branches to " + (status ? "Active" : "Inactive"));

        return branches.size();
    }

    @Transactional
    public Map<String, Object> bulkDelete(List<Long> branchIds) {
        if (branchIds == null || branchIds.isEmpty()) {
            return Map.of("deletedCount", 0, "skippedCount", 0, "skippedNames", List.of());
        }

        List<Branch> branches = branchRepository.findAllById(branchIds);
        List<Long> deleteIds = new ArrayList<>();
        List<String> skippedNames = new ArrayList<>();

        for (Branch b : branches) {
            long userCount = userRepository.countByBranchId(b.getId());
            long appCount = applicationRepository.countByBranchId(b.getId());

            if (userCount > 0 || appCount > 0) {
                List<String> reasons = new ArrayList<>();
                if (userCount > 0) reasons.add(userCount + " users");
                if (appCount > 0) reasons.add(appCount + " applications");
                skippedNames.add(b.getBranchName() + " [" + b.getBranchCode() + "] (" + String.join(", ", reasons) + ")");
            } else {
                deleteIds.add(b.getId());
            }
        }

        int deletedCount = 0;
        if (!deleteIds.isEmpty()) {
            deletedCount = branchRepository.deleteByIdsIn(deleteIds);
            auditService.log(getCurrentActor(), "BRANCH_BULK_DELETE", "Branch", "BULK",
                    "Bulk deleted " + deletedCount + " branches");
        }

        return Map.of(
                "deletedCount", deletedCount,
                "skippedCount", skippedNames.size(),
                "skippedNames", skippedNames
        );
    }

    @Transactional(readOnly = true)
    public BranchBulkPreviewResponseDto previewBulkImport(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Please select a valid Excel file (.xlsx or .xls) to upload.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.toLowerCase().endsWith(".xlsx") && !filename.toLowerCase().endsWith(".xls"))) {
            throw new BusinessException("Invalid file format. Only Excel files (.xlsx, .xls) are supported.");
        }

        List<BranchBulkItemDto> items = new ArrayList<>();
        Set<String> seenCodesInFile = new HashSet<>();
        Map<String, Branch> existingBranchMap = branchRepository.findAll().stream()
                .collect(Collectors.toMap(
                        b -> b.getBranchCode().trim().toLowerCase(),
                        b -> b,
                        (b1, b2) -> b1
                ));

        Map<String, Zone> zoneCodeMap = zoneRepository.findAll().stream()
                .collect(Collectors.toMap(
                        z -> z.getZoneCode().trim().toLowerCase(),
                        z -> z,
                        (z1, z2) -> z1
                ));

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                throw new BusinessException("The uploaded Excel file contains no data rows.");
            }

            int headerRowNum = -1;
            int branchCodeCol = -1;
            int branchNameCol = -1;
            int zoneCodeCol = -1;
            int zoneNameCol = -1;
            int districtCol = -1;
            int routingNumberCol = -1;
            int addressCol = -1;
            int phoneCol = -1;
            int emailCol = -1;

            int maxScanRows = Math.min(sheet.getLastRowNum(), 15);
            for (int r = 0; r <= maxScanRows; r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                for (int c = 0; c < row.getLastCellNum(); c++) {
                    Cell cell = row.getCell(c);
                    if (cell == null) continue;

                    String raw = getCellValueAsString(cell).trim().toLowerCase();
                    String headerVal = raw.replaceAll("[\\s_\\.\\-]+", "");
                    if (headerVal.isEmpty()) continue;

                    if (headerVal.equals("branchcode") || headerVal.equals("code") || headerVal.equals("bcode")) {
                        if (branchCodeCol == -1) branchCodeCol = c;
                    } else if (headerVal.equals("branchname") || headerVal.equals("name") || headerVal.equals("bname")) {
                        if (branchNameCol == -1) branchNameCol = c;
                    } else if (headerVal.equals("zoneid") || headerVal.equals("zonecode")) {
                        if (zoneCodeCol == -1) zoneCodeCol = c;
                    } else if (headerVal.equals("zonename") || headerVal.equals("zone")) {
                        if (zoneNameCol == -1) zoneNameCol = c;
                    } else if (headerVal.equals("district")) {
                        if (districtCol == -1) districtCol = c;
                    } else if (headerVal.equals("routingnumber") || headerVal.equals("routingno")) {
                        if (routingNumberCol == -1) routingNumberCol = c;
                    } else if (headerVal.equals("address") || headerVal.contains("address") || headerVal.contains("locat")) {
                        if (addressCol == -1) addressCol = c;
                    } else if (headerVal.equals("phone") || headerVal.contains("phone") || headerVal.contains("mobile")) {
                        if (phoneCol == -1) phoneCol = c;
                    } else if (headerVal.equals("email") || headerVal.contains("email")) {
                        if (emailCol == -1) emailCol = c;
                    }
                }

                if (branchCodeCol != -1 && branchNameCol != -1) {
                    headerRowNum = r;
                    break;
                }
            }

            if (headerRowNum == -1) {
                headerRowNum = 0;
                Row firstRow = sheet.getRow(0);
                int lastCell = (firstRow != null) ? firstRow.getLastCellNum() : 0;
                if (lastCell >= 2) {
                    branchCodeCol = 0;
                    branchNameCol = 1;
                    if (lastCell >= 3) addressCol = 2;
                } else {
                    throw new BusinessException("Could not detect Branch Code and Branch Name columns. Please ensure headers 'branch_code', 'branch_name', 'address' exist.");
                }
            }

            for (int r = headerRowNum + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String branchCode = getCellValueAsString(row.getCell(branchCodeCol)).trim();
                String branchName = getCellValueAsString(row.getCell(branchNameCol)).trim();
                String zoneCode = zoneCodeCol >= 0 ? getCellValueAsString(row.getCell(zoneCodeCol)).trim() : "";
                String zoneName = zoneNameCol >= 0 ? getCellValueAsString(row.getCell(zoneNameCol)).trim() : "";
                String district = districtCol >= 0 ? getCellValueAsString(row.getCell(districtCol)).trim() : "";
                String routingNumber = routingNumberCol >= 0 ? getCellValueAsString(row.getCell(routingNumberCol)).trim() : "";
                String address = addressCol >= 0 ? getCellValueAsString(row.getCell(addressCol)).trim() : "";
                String phone = phoneCol >= 0 ? getCellValueAsString(row.getCell(phoneCol)).trim() : "";
                String email = emailCol >= 0 ? getCellValueAsString(row.getCell(emailCol)).trim() : "";

                if (branchCode.isBlank() && branchName.isBlank() && address.isBlank()) {
                    continue;
                }

                if (branchCode.matches("^\\d+$") && branchCode.length() < 4) {
                    try {
                        branchCode = String.format("%04d", Long.parseLong(branchCode));
                    } catch (Exception ignored) {}
                }

                if (zoneCode.isBlank() && !zoneName.isBlank()) {
                    // Try to match zone code from zone name
                    for (Zone z : zoneCodeMap.values()) {
                        if (z.getZoneName().equalsIgnoreCase(zoneName)) {
                            zoneCode = z.getZoneCode();
                            break;
                        }
                    }
                } else if (!zoneCode.isBlank() && zoneName.isBlank()) {
                    Zone z = zoneCodeMap.get(zoneCode.toLowerCase());
                    if (z != null) {
                        zoneName = z.getZoneName();
                    }
                }

                BranchBulkItemDto item = BranchBulkItemDto.builder()
                        .rowIndex(r + 1)
                        .branchCode(branchCode)
                        .branchName(branchName)
                        .zoneId(zoneCode)
                        .zoneName(zoneName)
                        .district(district)
                        .routingNumber(routingNumber)
                        .address(address)
                        .phone(phone)
                        .email(email)
                        .build();

                if (branchCode.isBlank()) {
                    item.setStatus("INVALID");
                    item.setMessage("Branch Code is required");
                } else if (branchName.isBlank()) {
                    item.setStatus("INVALID");
                    item.setMessage("Branch Name is required");
                } else if (seenCodesInFile.contains(branchCode.toLowerCase())) {
                    item.setStatus("DUPLICATE_IN_FILE");
                    item.setMessage("Duplicate branch code in this upload file");
                } else if (existingBranchMap.containsKey(branchCode.toLowerCase())) {
                    Branch existing = existingBranchMap.get(branchCode.toLowerCase());
                    item.setStatus("EXISTS_IN_DB");
                    item.setExistingBranchName(existing.getBranchName());
                    item.setExistingZoneName(existing.getZoneName() != null ? existing.getZoneName() : "");
                    item.setExistingAddress(existing.getAddress() != null ? existing.getAddress() : "");

                    boolean nameChanged = !branchName.equalsIgnoreCase(existing.getBranchName().trim());
                    String existingAddr = existing.getAddress() != null ? existing.getAddress().trim() : "";
                    boolean addrChanged = !address.equalsIgnoreCase(existingAddr);
                    String existingZone = existing.getZoneId() != null ? existing.getZoneId().trim() : "";
                    boolean zoneChanged = !zoneCode.isBlank() && !zoneCode.equalsIgnoreCase(existingZone);

                    if (nameChanged || addrChanged || zoneChanged) {
                        item.setHasChanges(true);
                        List<String> diffs = new ArrayList<>();
                        if (nameChanged) diffs.add("Name updated");
                        if (zoneChanged) diffs.add("Zone: " + zoneName);
                        if (addrChanged) diffs.add("Address updated");
                        item.setMessage("Exists with changes (" + String.join(", ", diffs) + ")");
                    } else {
                        item.setHasChanges(false);
                        item.setMessage("Exists in DB with identical data");
                    }
                    seenCodesInFile.add(branchCode.toLowerCase());
                } else {
                    item.setStatus("NEW");
                    item.setMessage("Ready to import");
                    seenCodesInFile.add(branchCode.toLowerCase());
                }

                items.add(item);
            }

        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            throw new BusinessException("Failed to parse Excel file: " + e.getMessage());
        }

        int newCount = (int) items.stream().filter(i -> "NEW".equals(i.getStatus())).count();
        int existingCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getStatus()) || "DUPLICATE_IN_FILE".equals(i.getStatus())).count();
        int existingChangedCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getStatus()) && i.isHasChanges()).count();
        int existingIdenticalCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getStatus()) && !i.isHasChanges()).count();
        int invalidCount = (int) items.stream().filter(i -> "INVALID".equals(i.getStatus())).count();

        return BranchBulkPreviewResponseDto.builder()
                .success(true)
                .message("File validated successfully")
                .totalRows(items.size())
                .newCount(newCount)
                .existingCount(existingCount)
                .existingChangedCount(existingChangedCount)
                .existingIdenticalCount(existingIdenticalCount)
                .invalidCount(invalidCount)
                .items(items)
                .build();
    }

    @Transactional
    public Map<String, Object> confirmBulkImport(List<BranchBulkItemDto> items, boolean overwriteExisting) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException("No branch items provided for import.");
        }

        int importedCount = 0;
        int updatedCount = 0;

        for (BranchBulkItemDto item : items) {
            String code = item.getBranchCode() != null ? item.getBranchCode().trim() : "";
            String name = item.getBranchName() != null ? item.getBranchName().trim() : "";
            String zoneId = item.getZoneId() != null ? item.getZoneId().trim() : null;
            String zoneName = item.getZoneName() != null ? item.getZoneName().trim() : null;
            String district = item.getDistrict() != null ? item.getDistrict().trim() : null;
            String routingNumber = item.getRoutingNumber() != null ? item.getRoutingNumber().trim() : null;
            String address = item.getAddress() != null ? item.getAddress().trim() : "";
            String phone = item.getPhone() != null ? item.getPhone().trim() : null;
            String email = item.getEmail() != null ? item.getEmail().trim() : null;

            if (code.isBlank() || name.isBlank()) {
                continue;
            }

            Optional<Branch> existingOpt = branchRepository.findByBranchCode(code);

            if (existingOpt.isEmpty()) {
                Branch branch = Branch.builder()
                        .branchCode(code)
                        .branchName(name)
                        .zoneId(zoneId)
                        .zoneName(zoneName)
                        .district(district)
                        .routingNumber(routingNumber)
                        .address(address)
                        .phone(phone)
                        .email(email)
                        .status(true)
                        .build();
                branchRepository.save(branch);
                importedCount++;
            } else if (overwriteExisting) {
                Branch existing = existingOpt.get();
                existing.setBranchName(name);
                if (zoneId != null && !zoneId.isBlank()) existing.setZoneId(zoneId);
                if (zoneName != null && !zoneName.isBlank()) existing.setZoneName(zoneName);
                if (district != null && !district.isBlank()) existing.setDistrict(district);
                if (routingNumber != null && !routingNumber.isBlank()) existing.setRoutingNumber(routingNumber);
                if (address != null && !address.isBlank()) existing.setAddress(address);
                if (phone != null && !phone.isBlank()) existing.setPhone(phone);
                if (email != null && !email.isBlank()) existing.setEmail(email);
                branchRepository.save(existing);
                updatedCount++;
            }
        }

        if (importedCount > 0 || updatedCount > 0) {
            auditService.log(getCurrentActor(), "BRANCH_BULK_IMPORT", "Branch", "BULK",
                    "Bulk imported " + importedCount + " new branches and updated " + updatedCount + " existing branches from Excel");
        }

        return Map.of(
                "importedCount", importedCount,
                "updatedCount", updatedCount,
                "totalProcessed", importedCount + updatedCount
        );
    }

    public byte[] exportBranchesToExcel() {
        List<BranchResponseDto> branches = getAllBranches();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Branches");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.LEFT);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.LEFT);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"SL", "Branch Code", "Branch Name", "Zone Code", "Zone Name", "District", "Routing No", "Address", "Phone", "Email", "Assigned Users", "Status"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (BranchResponseDto b : branches) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(rowIdx - 1);
                row.createCell(1).setCellValue(b.getBranchCode() != null ? b.getBranchCode() : "");
                row.createCell(2).setCellValue(b.getBranchName() != null ? b.getBranchName() : "");
                row.createCell(3).setCellValue(b.getZoneId() != null ? b.getZoneId() : "");
                row.createCell(4).setCellValue(b.getZoneName() != null ? b.getZoneName() : "");
                row.createCell(5).setCellValue(b.getDistrict() != null ? b.getDistrict() : "");
                row.createCell(6).setCellValue(b.getRoutingNumber() != null ? b.getRoutingNumber() : "");
                row.createCell(7).setCellValue(b.getAddress() != null ? b.getAddress() : "");
                row.createCell(8).setCellValue(b.getPhone() != null ? b.getPhone() : "");
                row.createCell(9).setCellValue(b.getEmail() != null ? b.getEmail() : "");
                row.createCell(10).setCellValue(b.getAssignedUsersCount());
                row.createCell(11).setCellValue(b.isStatus() ? "Active" : "Inactive");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1200, 3500));
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new BusinessException("Failed to export branches to Excel: " + e.getMessage());
        }
    }

    public byte[] generateSampleTemplate() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Branches");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row header = sheet.createRow(0);
            String[] headers = {"branch_code", "branch_name", "zone_id", "zone_name", "district", "routing_number", "address", "phone", "email"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            String[][] sampleData = {
                    {"0501", "Dhanmondi Branch", "7000", "Dhaka North Zone", "Dhaka", "235260501", "House #12, Road #4, Dhanmondi R/A, Dhaka-1205", "01700000010", "dhanmondi@uttarabank-bd.com"},
                    {"0502", "Mirpur 10 Branch", "7000", "Dhaka North Zone", "Dhaka", "235260502", "Plot #15, Block #A, Section #10, Mirpur, Dhaka-1216", "01700000011", "mirpur@uttarabank-bd.com"},
                    {"0503", "Khulna Main Branch", "1200", "Khulna Zone", "Khulna", "235260503", "35 Sir Iqbal Road, Khulna-9100", "01700000012", "khulna@uttarabank-bd.com"}
            };

            for (int r = 0; r < sampleData.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < sampleData[r].length; c++) {
                    row.createCell(c).setCellValue(sampleData[r][c]);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1200, 4500));
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Failed to generate sample template: " + e.getMessage());
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        DataFormatter dataFormatter = new DataFormatter();
        try {
            return switch (cell.getCellType()) {
                case STRING -> cell.getStringCellValue().trim();
                case NUMERIC -> {
                    if (DateUtil.isCellDateFormatted(cell)) {
                        yield dataFormatter.formatCellValue(cell).trim();
                    } else {
                        double num = cell.getNumericCellValue();
                        if (num == (long) num) {
                            yield String.valueOf((long) num);
                        } else {
                            yield String.valueOf(num);
                        }
                    }
                }
                case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
                case FORMULA -> {
                    try {
                        yield dataFormatter.formatCellValue(cell).trim();
                    } catch (Exception e) {
                        yield "";
                    }
                }
                default -> dataFormatter.formatCellValue(cell).trim();
            };
        } catch (Exception e) {
            return "";
        }
    }

    private BranchResponseDto mapToDto(Branch branch, long userCount) {
        return BranchResponseDto.builder()
                .id(branch.getId())
                .branchCode(branch.getBranchCode())
                .branchName(branch.getBranchName())
                .zoneId(branch.getZoneId())
                .zoneName(branch.getZoneName())
                .routingNumber(branch.getRoutingNumber())
                .district(branch.getDistrict())
                .address(branch.getAddress())
                .phone(branch.getPhone())
                .email(branch.getEmail())
                .status(branch.isStatus())
                .assignedUsersCount(userCount)
                .build();
    }
}
