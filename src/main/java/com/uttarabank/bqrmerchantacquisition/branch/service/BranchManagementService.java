package com.uttarabank.bqrmerchantacquisition.branch.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchFormDto;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchResponseDto;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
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
    private final com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService;

    public BranchManagementService(BranchRepository branchRepository,
                                   UserRepository userRepository,
                                   ApplicationRepository applicationRepository,
                                   com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService) {
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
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
        java.util.Map<Long, Long> branchUserCounts = allUsers.stream()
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

    @Transactional
    public void createBranch(BranchFormDto dto) {
        String code = dto.getBranchCode().trim();
        if (branchRepository.existsByBranchCode(code)) {
            throw new IllegalArgumentException("Branch Code '" + code + "' already exists.");
        }

        Branch branch = Branch.builder()
                .branchCode(code)
                .branchName(dto.getBranchName().trim())
                .address(dto.getAddress() != null ? dto.getAddress().trim() : "")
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

        branch.setBranchCode(code);
        branch.setBranchName(dto.getBranchName().trim());
        branch.setAddress(dto.getAddress() != null ? dto.getAddress().trim() : "");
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

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                throw new BusinessException("The uploaded Excel file contains no data rows.");
            }

            int headerRowNum = -1;
            int branchCodeCol = -1;
            int branchNameCol = -1;
            int addressCol = -1;

            // Scan through first 15 rows to find the actual header row
            int maxScanRows = Math.min(sheet.getLastRowNum(), 15);
            for (int r = 0; r <= maxScanRows; r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                int candidateCodeCol = -1;
                int candidateNameCol = -1;
                int candidateAddressCol = -1;

                for (int c = 0; c < row.getLastCellNum(); c++) {
                    Cell cell = row.getCell(c);
                    if (cell == null) continue;

                    String raw = getCellValueAsString(cell).trim().toLowerCase();
                    String headerVal = raw.replaceAll("[\\s_\\.\\-]+", "");
                    if (headerVal.isEmpty()) continue;

                    if (headerVal.equals("branchcode") || headerVal.equals("branchid") || headerVal.equals("code") 
                            || headerVal.equals("bcode") || headerVal.equals("brcode") || headerVal.equals("branchno")
                            || (headerVal.contains("code") && !headerVal.contains("routing") && !headerVal.contains("postal") && !headerVal.contains("zip"))) {
                        if (candidateCodeCol == -1) candidateCodeCol = c;
                    } else if (headerVal.equals("branchname") || headerVal.equals("nameofbranch") || headerVal.equals("name") 
                            || headerVal.equals("bname") || headerVal.equals("brname") || headerVal.equals("branch") || headerVal.equals("officename")
                            || (headerVal.contains("name") && !headerVal.contains("user") && !headerVal.contains("owner") && !headerVal.contains("manager"))) {
                        if (candidateNameCol == -1) candidateNameCol = c;
                    } else if (headerVal.equals("address") || headerVal.equals("branchaddress") || headerVal.equals("location") 
                            || headerVal.equals("addr") || headerVal.equals("addressline") || headerVal.contains("address") || headerVal.contains("locat")) {
                        if (candidateAddressCol == -1) candidateAddressCol = c;
                    }
                }

                if (candidateCodeCol != -1 && candidateNameCol != -1) {
                    headerRowNum = r;
                    branchCodeCol = candidateCodeCol;
                    branchNameCol = candidateNameCol;
                    addressCol = candidateAddressCol;
                    break;
                }
            }

            // Fallback for missing header names if file is raw positional columns
            if (headerRowNum == -1) {
                headerRowNum = 0;
                Row firstRow = sheet.getRow(0);
                int lastCell = (firstRow != null) ? firstRow.getLastCellNum() : 0;
                if (lastCell >= 2) {
                    branchCodeCol = 0;
                    branchNameCol = 1;
                    if (lastCell >= 3) addressCol = 2;
                } else {
                    throw new BusinessException("Could not detect Branch Code and Branch Name columns. Please ensure headers 'branch_code', 'branch_name', 'address' exist or download the sample template.");
                }
            }

            for (int r = headerRowNum + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String branchCode = getCellValueAsString(row.getCell(branchCodeCol)).trim();
                String branchName = getCellValueAsString(row.getCell(branchNameCol)).trim();
                String address = addressCol >= 0 ? getCellValueAsString(row.getCell(addressCol)).trim() : "";

                if (branchCode.isBlank() && branchName.isBlank() && address.isBlank()) {
                    continue;
                }

                // If branch code is pure digits and less than 4 digits, format to standard 4-digit bank branch code (e.g. 501 -> 0501)
                if (branchCode.matches("^\\d+$") && branchCode.length() < 4) {
                    try {
                        branchCode = String.format("%04d", Long.parseLong(branchCode));
                    } catch (Exception ignored) {}
                }

                BranchBulkItemDto item = BranchBulkItemDto.builder()
                        .rowIndex(r + 1)
                        .branchCode(branchCode)
                        .branchName(branchName)
                        .address(address)
                        .build();

                // Parameter validation
                if (branchCode.isBlank()) {
                    item.setStatus("INVALID");
                    item.setMessage("Branch Code is required");
                } else if (branchName.isBlank()) {
                    item.setStatus("INVALID");
                    item.setMessage("Branch Name is required");
                } else if (branchCode.length() > 50) {
                    item.setStatus("INVALID");
                    item.setMessage("Branch Code exceeds 50 characters limit");
                } else if (branchName.length() > 150) {
                    item.setStatus("INVALID");
                    item.setMessage("Branch Name exceeds 150 characters limit");
                } else if (seenCodesInFile.contains(branchCode.toLowerCase())) {
                    item.setStatus("DUPLICATE_IN_FILE");
                    item.setMessage("Duplicate branch code in this upload file");
                } else if (existingBranchMap.containsKey(branchCode.toLowerCase())) {
                    Branch existing = existingBranchMap.get(branchCode.toLowerCase());
                    item.setStatus("EXISTS_IN_DB");
                    item.setExistingBranchName(existing.getBranchName());
                    item.setExistingAddress(existing.getAddress() != null ? existing.getAddress() : "");
                    
                    boolean nameChanged = !branchName.equalsIgnoreCase(existing.getBranchName().trim());
                    String existingAddr = existing.getAddress() != null ? existing.getAddress().trim() : "";
                    boolean addrChanged = !address.equalsIgnoreCase(existingAddr);

                    if (nameChanged || addrChanged) {
                        item.setHasChanges(true);
                        List<String> diffs = new ArrayList<>();
                        if (nameChanged) diffs.add("Name: '" + existing.getBranchName() + "' ➔ '" + branchName + "'");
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
            String address = item.getAddress() != null ? item.getAddress().trim() : "";

            if (code.isBlank() || name.isBlank()) {
                continue;
            }

            Optional<Branch> existingOpt = branchRepository.findByBranchCode(code);

            if (existingOpt.isEmpty()) {
                // New Branch
                Branch branch = Branch.builder()
                        .branchCode(code)
                        .branchName(name)
                        .address(address)
                        .status(true)
                        .build();
                branchRepository.save(branch);
                importedCount++;
            } else if (overwriteExisting) {
                // Overwrite / Update existing Branch
                Branch existing = existingOpt.get();
                existing.setBranchName(name);
                existing.setAddress(address);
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

    public byte[] generateSampleTemplate() {
        try {
            org.springframework.core.io.ClassPathResource resource = 
                    new org.springframework.core.io.ClassPathResource("static/samples/Sample_Branch_Import.xlsx");
            if (resource.exists()) {
                try (InputStream in = resource.getInputStream()) {
                    return in.readAllBytes();
                }
            }
        } catch (Exception ignored) {
        }

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Branches");

            // Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.LEFT);

            // Data Style
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.LEFT);

            // Create Header Row
            Row header = sheet.createRow(0);
            String[] headers = {"branch_code", "branch_name", "address"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Sample Data
            String[][] sampleData = {
                    {"0501", "Dhanmondi Branch", "House #12, Road #4, Dhanmondi R/A, Dhaka-1205"},
                    {"0502", "Mirpur 10 Branch", "Plot #15, Block #A, Section #10, Mirpur, Dhaka-1216"},
                    {"0503", "Khulna Main Branch", "35 Sir Iqbal Road, Khulna-9100"}
            };

            for (int r = 0; r < sampleData.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < sampleData[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(sampleData[r][c]);
                    cell.setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1200, 4500));
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new BusinessException("Failed to generate sample template: " + e.getMessage());
        }
    }

    private final DataFormatter dataFormatter = new DataFormatter();

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        try {
            return switch (cell.getCellType()) {
                case STRING -> cell.getStringCellValue().trim();
                case NUMERIC -> {
                    if (DateUtil.isCellDateFormatted(cell)) {
                        yield cell.getLocalDateTimeCellValue().toLocalDate().toString();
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
            try {
                return dataFormatter.formatCellValue(cell).trim();
            } catch (Exception ex) {
                return "";
            }
        }
    }

    private BranchResponseDto mapToDto(Branch branch, long userCount) {
        return BranchResponseDto.builder()
                .id(branch.getId())
                .branchCode(branch.getBranchCode())
                .branchName(branch.getBranchName())
                .address(branch.getAddress())
                .status(branch.isStatus())
                .assignedUsersCount(userCount)
                .build();
    }
}
