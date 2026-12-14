package com.uttarabank.bqrmerchantacquisition.export.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.BusinessTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.PaymentModeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory;
import com.uttarabank.bqrmerchantacquisition.domain.application.BusinessType;
import com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalType;
import com.uttarabank.bqrmerchantacquisition.domain.location.District;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.export.domain.ItclExportBatch;
import com.uttarabank.bqrmerchantacquisition.export.domain.ItclExportBatchItem;
import com.uttarabank.bqrmerchantacquisition.export.domain.ItclFormOverride;
import com.uttarabank.bqrmerchantacquisition.export.dto.BatchItemResponseDto;
import com.uttarabank.bqrmerchantacquisition.export.dto.ItclConfigurationFormDto;
import com.uttarabank.bqrmerchantacquisition.export.repository.ItclExportBatchRepository;
import com.uttarabank.bqrmerchantacquisition.export.repository.ItclFormOverrideRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class ItclExportServiceImpl implements ItclExportService {

    private static final String[] HEADERS = {
            "FILE_ID", "MERCHANT_ID", "MERCHANT_NAME", "TYPE_OF_BUSINESS", "AGREEMENT_DATE",
            "OWNER_NAME", "PHONE", "MOBILE_NO", "EMAIL", "COMPANY_ADDRESS", "CONTACT_ADDRESS",
            "DAILY_LIMIT", "MONTHLY_LIMIT", "DIVISION", "DISTRICT", "POSTAL_CODE",
            "TERMINAL_ID", "QR_TYPE", "T_TYPE", "TERMINAL_NAME", "T_PER_ADDRESS", "T_LOCATION",
            "T_MOBILE_NO", "T_SETTLEMENT_PROCESS", "T_PAYMENT_MODE", "T_SETTLEMENT_BANK",
            "T_SETTLEMENT_ACCOUNT", "T_ACCOUNT_NAME", "T_FEES_TYPE_ID",
            "ONUS_MDR[ACCOUNT/DEBIT/PREPAID]", "ONUS_MDR[CREDIT/MFS/PSP]",
            "OTHER_MDR[ACCOUNT/DEBIT/PREPAID]", "OTHER_MDR[CREDIT/MFS/PSP]",
            "T_PER_ADDRESS", "T_MCC", "T_DIVISION", "T_DISTRICT", "T_DAILY_LIMIT", "T_MONTHLY_LIMIT",
            "PHOTO_NAME"
    };

    private final ApplicationRepository applicationRepository;
    private final BusinessTypeRepository businessTypeRepository;
    private final PaymentModeRepository paymentModeRepository;
    private final TerminalTypeRepository terminalTypeRepository;
    private final ItclExportBatchRepository itclExportBatchRepository;
    private final ApplicationWorkflowService workflowService;
    private final AuditService auditService;
    private final TemplateEngine templateEngine;
    private final BqrApplicationStatusHistoryRepository statusHistoryRepository;
    private final ItclFormOverrideRepository itclFormOverrideRepository;

    private volatile String cachedItclLogoUri;
    private volatile String cachedQcashLogoUri;
    private volatile String cachedWatermarkUri;
    private volatile String cachedCheckmarkUri;

    public ItclExportServiceImpl(ApplicationRepository applicationRepository,
                                  BusinessTypeRepository businessTypeRepository,
                                  PaymentModeRepository paymentModeRepository,
                                  TerminalTypeRepository terminalTypeRepository,
                                  ItclExportBatchRepository itclExportBatchRepository,
                                  ApplicationWorkflowService workflowService,
                                  AuditService auditService,
                                  TemplateEngine templateEngine,
                                  BqrApplicationStatusHistoryRepository statusHistoryRepository,
                                  ItclFormOverrideRepository itclFormOverrideRepository) {
        this.applicationRepository = applicationRepository;
        this.businessTypeRepository = businessTypeRepository;
        this.paymentModeRepository = paymentModeRepository;
        this.terminalTypeRepository = terminalTypeRepository;
        this.itclExportBatchRepository = itclExportBatchRepository;
        this.workflowService = workflowService;
        this.auditService = auditService;
        this.templateEngine = templateEngine;
        this.statusHistoryRepository = statusHistoryRepository;
        this.itclFormOverrideRepository = itclFormOverrideRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Application> getApprovedApplicationsForExport() {
        return applicationRepository.findApprovedApplicationsForExport();
    }

    @Override
    @Transactional(readOnly = true)
    public long countApprovedApplicationsForExport() {
        return applicationRepository.countApprovedApplicationsForExport();
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.uttarabank.bqrmerchantacquisition.export.dto.BatchSummaryDto> getAllBatches() {
        List<Object[]> results = itclExportBatchRepository.findAllBatchSummariesNative();
        List<com.uttarabank.bqrmerchantacquisition.export.dto.BatchSummaryDto> dtos = new java.util.ArrayList<>();
        for (Object[] row : results) {
            java.time.LocalDate exportDate = null;
            if (row[2] != null) {
                if (row[2] instanceof java.sql.Date) {
                    exportDate = ((java.sql.Date) row[2]).toLocalDate();
                } else {
                    // Try to convert string/timestamp to LocalDate
                    exportDate = java.time.LocalDate.parse(row[2].toString());
                }
            }
            
            java.time.LocalDateTime createdAt = null;
            if (row[6] != null) {
                if (row[6] instanceof java.sql.Timestamp) {
                    createdAt = ((java.sql.Timestamp) row[6]).toLocalDateTime();
                } else {
                    createdAt = java.time.LocalDateTime.parse(row[6].toString().replace(" ", "T"));
                }
            }
            
            dtos.add(new com.uttarabank.bqrmerchantacquisition.export.dto.BatchSummaryDto(
                ((Number) row[0]).longValue(),
                (String) row[1],
                exportDate,
                ((Number) row[3]).intValue(),
                ((Number) row[4]).intValue(),
                (String) row[5],
                createdAt,
                (String) row[7]
            ));
        }
        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public long countAllBatches() {
        return itclExportBatchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public ItclExportBatch getBatchById(Long batchId) {
        return itclExportBatchRepository.findByIdWithDetails(batchId)
                .or(() -> itclExportBatchRepository.findById(batchId))
                .orElseThrow(() -> new BusinessException("Batch not found with ID: " + batchId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BatchItemResponseDto> getBatchItems(Long batchId) {
        ItclExportBatch batch = getBatchById(batchId);
        return batch.getItems().stream()
                .map(item -> {
                    Application app = item.getApplication();
                    ApplicationStatus appStatus = app != null ? app.getStatus() : null;
                    return BatchItemResponseDto.builder()
                            .id(item.getId())
                            .applicationId(app != null ? app.getId() : null)
                            .applicationNo(app != null ? app.getApplicationNo() : "-")
                            .merchantName(app != null ? app.getMerchantName() : "-")
                            .ownerName(app != null ? app.getOwnerName() : "-")
                            .settlementAccount(app != null ? app.getSettlementAccount() : "-")
                            .contactNo(app != null ? app.getContactNo() : "-")
                            .branchName(app != null && app.getBranch() != null ? app.getBranch().getBranchName() : "-")
                            .terminalCount(app != null && app.getTerminals() != null ? app.getTerminals().size() : 0)
                            .status(appStatus != null ? appStatus.name() : "SENT_TO_VENDOR")
                            .statusDisplayName(appStatus != null ? appStatus.getDisplayName() : "Processing")
                            .statusBadgeClass(appStatus != null ? appStatus.getBadgeClass() : "info")
                            .createdAt(item.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ItclExportBatch generateBatch(List<Long> applicationIds, User currentUser) {
        if (applicationIds == null || applicationIds.isEmpty()) {
            throw new BusinessException("Please select at least one application to generate a batch.");
        }

        List<Application> applications = applicationRepository.findAllById(applicationIds);
        if (applications.isEmpty()) {
            throw new BusinessException("No valid applications found for the selected IDs.");
        }

        LocalDate today = LocalDate.now();
        int nextSequence = itclExportBatchRepository.findMaxSequenceNoForDate(today).orElse(0) + 1;
        String fileId = "QR" + today.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%02d", nextSequence);

        ItclExportBatch batch = ItclExportBatch.builder()
                .exportDate(today)
                .sequenceNo(nextSequence)
                .fileId(fileId)
                .status("PROCESSING")
                .createdBy(currentUser != null ? currentUser.getUsername() : "SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();

        int totalApps = 0;
        int totalTerminals = 0;
        List<ItclExportBatchItem> items = new ArrayList<>();

        for (Application app : applications) {
            List<Terminal> exportableTerminals = app.getTerminals().stream()
                    .filter(t -> t.getStatus() == TerminalStatus.APPROVED)
                    .collect(Collectors.toList());
            if (exportableTerminals.isEmpty()) {
                continue;
            }

            workflowService.markSentToVendor(app, exportableTerminals, currentUser);
            applicationRepository.save(app);

            totalApps++;
            totalTerminals += exportableTerminals.size();

            for (Terminal term : exportableTerminals) {
                items.add(ItclExportBatchItem.builder()
                        .batch(batch)
                        .application(app)
                        .terminal(term)
                        .createdAt(LocalDateTime.now())
                        .build());
            }
        }

        if (totalApps == 0) {
            throw new BusinessException("None of the selected applications have any approved terminals left to export.");
        }

        batch.setTotalApplications(totalApps);
        batch.setTotalTerminals(totalTerminals);
        batch.setItems(items);

        ItclExportBatch savedBatch = itclExportBatchRepository.save(batch);

        auditService.log(currentUser != null ? currentUser.getUsername() : "SYSTEM",
                "BATCH_GENERATE",
                "ItclExportBatch",
                savedBatch.getId().toString(),
                "Generated batch " + fileId + " with " + totalApps + " application(s) and " + totalTerminals + " terminal(s)");

        return savedBatch;
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream downloadBatchExcel(Long batchId) {
        ItclExportBatch batch = getBatchById(batchId);
        return generateWorkbook(batch);
    }

    @Override
    @Transactional
    public ByteArrayInputStream exportToItclExcel(List<Long> applicationIds, User currentUser) {
        ItclExportBatch batch = generateBatch(applicationIds, currentUser);
        return downloadBatchExcel(batch.getId());
    }

    private ByteArrayInputStream generateWorkbook(ItclExportBatch batch) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("ITCL_BQR_Acquisition");

            CellStyle headerCellStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            DataFormat dataFormat = workbook.createDataFormat();

            CellStyle dateCellStyle = workbook.createCellStyle();
            dateCellStyle.setDataFormat(dataFormat.getFormat("dd/MM/yyyy"));

            CellStyle textCellStyle = workbook.createCellStyle();
            textCellStyle.setDataFormat(dataFormat.getFormat("@"));

            // Set column default style for text columns in Excel
            sheet.setDefaultColumnStyle(37, textCellStyle);
            sheet.setDefaultColumnStyle(38, textCellStyle);

            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < HEADERS.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(HEADERS[col]);
                cell.setCellStyle(headerCellStyle);
            }

            int rowIdx = 1;
            int merchantSeq = 1;
            List<ItclExportBatchItem> items = batch.getItems();
            if (items != null) {
                for (ItclExportBatchItem item : items) {
                    Application app = item.getApplication();
                    if (app == null) {
                        continue;
                    }

                    int businessTypeCode = resolveBusinessTypeCode(app);
                    int paymentModeCode = resolvePaymentModeCode(app);
                    int terminalTypeCode = resolveTerminalTypeCode(app);
                    int divisionCode = resolveDivisionCode(app);
                    int districtCode = resolveDistrictCode(app);
                    LocalDate agreementDate = app.getAgreementDate() != null ? app.getAgreementDate() : (app.getCreatedAt() != null ? app.getCreatedAt().toLocalDate() : LocalDate.now());

                    Terminal terminal = item.getTerminal();
                    // Fallback for legacy batch items where terminal was not tracked individually
                    List<Terminal> terminalsToWrite = (terminal != null) ? List.of(terminal) :
                            (app.getTerminals() != null ? app.getTerminals().stream().filter(t -> t.getStatus() != TerminalStatus.PENDING_APPROVAL && t.getStatus() != TerminalStatus.AUTHORIZED_BY_BRANCH).toList() : List.of());

                    for (Terminal t : terminalsToWrite) {
                        Row row = sheet.createRow(rowIdx++);

                        row.createCell(0).setCellValue(batch.getFileId());
                        // MERCHANT_ID - sequential starting at 1 for this specific batch
                        row.createCell(1).setCellValue(merchantSeq++);

                        row.createCell(2).setCellValue(app.getMerchantName() != null ? app.getMerchantName() : "");
                        row.createCell(3).setCellValue(businessTypeCode);

                        Cell agreementDateCell = row.createCell(4);
                        agreementDateCell.setCellValue(agreementDate);
                        agreementDateCell.setCellStyle(dateCellStyle);

                        row.createCell(5).setCellValue(app.getOwnerName() != null ? app.getOwnerName() : "");
                        row.createCell(6).setCellValue(app.getContactNo() != null ? app.getContactNo() : "");
                        row.createCell(7).setCellValue(t.getTerminalMobileNo() != null ? t.getTerminalMobileNo() : "");
                        row.createCell(8).setCellValue(app.getEmail() != null ? app.getEmail() : "");
                        row.createCell(9).setCellValue(app.getCompanyAddress() != null ? app.getCompanyAddress() : "");
                        row.createCell(10).setCellValue(app.getContactAddress() != null ? app.getContactAddress() : "");
                        row.createCell(11).setCellValue(app.getDailyLimit() != null ? app.getDailyLimit().doubleValue() : 0.0);
                        row.createCell(12).setCellValue(app.getMonthlyLimit() != null ? app.getMonthlyLimit().doubleValue() : 0.0);
                        row.createCell(13).setCellValue(divisionCode);
                        row.createCell(14).setCellValue(districtCode);
                        row.createCell(15).setCellValue(app.getPostalCode() != null ? app.getPostalCode() : "");

                        row.createCell(16).setCellValue(terminalIdFor(t, app));
                        row.createCell(17).setCellValue(1); // QR_TYPE - always 1
                        row.createCell(18).setCellValue(terminalTypeCode);
                        row.createCell(19).setCellValue(t.getTerminalName() != null ? t.getTerminalName().trim().toUpperCase() : "");
                        row.createCell(20).setCellValue(app.getCompanyAddress() != null ? app.getCompanyAddress() : "");
                        row.createCell(21).setCellValue(t.getLocation() != null ? t.getLocation().trim().toUpperCase() : "");
                        row.createCell(22).setCellValue(t.getTerminalMobileNo() != null ? t.getTerminalMobileNo() : "");
                        row.createCell(23).setCellValue(3); // T_SETTLEMENT_PROCESS - Transaction Base
                        row.createCell(24).setCellValue(paymentModeCode);
                        row.createCell(25).setCellValue("UBL");
                        row.createCell(26).setCellValue(app.getSettlementAccount() != null ? app.getSettlementAccount() : "");
                        row.createCell(27).setCellValue(app.getAccountName() != null ? app.getAccountName() : "");
                        row.createCell(28).setCellValue(app.getFeesType() != null ? app.getFeesType().getCode() : 1);
                        row.createCell(29).setCellValue(app.getOnUsMdrAccount() != null ? app.getOnUsMdrAccount().doubleValue() : 0.0);
                        row.createCell(30).setCellValue(app.getOnUsMdrCredit() != null ? app.getOnUsMdrCredit().doubleValue() : 0.0);
                        row.createCell(31).setCellValue(app.getOtherMdrAccount() != null ? app.getOtherMdrAccount().doubleValue() : 0.0);
                        row.createCell(32).setCellValue(app.getOtherMdrCredit() != null ? app.getOtherMdrCredit().doubleValue() : 0.0);
                        row.createCell(33).setCellValue(app.getCompanyAddress() != null ? app.getCompanyAddress() : "");
                        row.createCell(34).setCellValue(t.getMcc() != null ? t.getMcc() : "");
                        row.createCell(35).setCellValue(divisionCode);
                        row.createCell(36).setCellValue(districtCode);

                        // T_DAILY_LIMIT (Col 37) & T_MONTHLY_LIMIT (Col 38) as Text type
                        Cell tDailyLimitCell = row.createCell(37, org.apache.poi.ss.usermodel.CellType.STRING);
                        tDailyLimitCell.setCellValue(app.getDailyLimit() != null ? app.getDailyLimit().toPlainString() : "0");
                        tDailyLimitCell.setCellStyle(textCellStyle);

                        Cell tMonthlyLimitCell = row.createCell(38, org.apache.poi.ss.usermodel.CellType.STRING);
                        tMonthlyLimitCell.setCellValue(app.getMonthlyLimit() != null ? app.getMonthlyLimit().toPlainString() : "0");
                        tMonthlyLimitCell.setCellStyle(textCellStyle);

                        row.createCell(39); // PHOTO_NAME
                    }
                }
            }

            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new BusinessException("Failed to generate ITCL Excel export: " + e.getMessage());
        }
    }

    private int terminalIdFor(Terminal terminal, Application app) {
        int index = app.getTerminals().indexOf(terminal);
        return index >= 0 ? (index + 1) : 1;
    }

    private int resolveBusinessTypeCode(Application app) {
        if (app.getBusinessType() == null || app.getBusinessType().isBlank()) {
            return 1;
        }
        return businessTypeRepository.findByDescriptionIgnoreCase(app.getBusinessType())
                .map(b -> b.getId().intValue())
                .orElse(1);
    }

    private int resolvePaymentModeCode(Application app) {
        if (app.getPaymentMethod() == null || app.getPaymentMethod().isBlank()) {
            return 1;
        }
        return paymentModeRepository.findByPaymentModeIgnoreCase(app.getPaymentMethod())
                .map(PaymentMode::getId)
                .orElse(1);
    }

    private int resolveTerminalTypeCode(Application app) {
        if (app.getMerchantType() == null || app.getMerchantType().isBlank()) {
            return 1;
        }
        return terminalTypeRepository.findByMerchantTypeIgnoreCase(app.getMerchantType())
                .map(t -> t.getId().intValue())
                .orElse(1);
    }

    private int resolveDivisionCode(Application app) {
        District district = app.getDistrictRef();
        if (district != null && district.getDivision() != null && district.getDivision().getDivisionCode() != null) {
            try {
                return Integer.parseInt(district.getDivision().getDivisionCode().trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 1;
    }

    private int resolveDistrictCode(Application app) {
        District district = app.getDistrictRef();
        if (district != null && district.getDistrictCode() != null) {
            try {
                return Integer.parseInt(district.getDistrictCode().trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 1;
    }

    @Override
    @Transactional(readOnly = true)
    public ItclConfigurationFormDto getItclConfigurationFormData(Long applicationId) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found with ID: " + applicationId));

        Terminal primaryTerminal = (app.getTerminals() != null && !app.getTerminals().isEmpty())
                ? app.getTerminals().get(0)
                : null;

        int numTerminals = (app.getTerminals() != null && !app.getTerminals().isEmpty())
                ? app.getTerminals().size()
                : 1;

        String pMethod = app.getPaymentMethod() != null ? app.getPaymentMethod().trim().toUpperCase() : "";
        boolean isPayorder = pMethod.contains("PAYORDER");
        boolean isEftn = pMethod.contains("EFTN") || pMethod.contains("BEFTN") || pMethod.contains("IBFT");
        boolean isOwnAccount = !isPayorder && !isEftn;

        String mdr = "";
        if (app.getOnUsMdrAccount() != null) {
            mdr = app.getOnUsMdrAccount().stripTrailingZeros().toPlainString();
        } else if (app.getOtherMdrAccount() != null) {
            mdr = app.getOtherMdrAccount().stripTrailingZeros().toPlainString();
        }

        String serialNo = "";
        String brand = "WIZAR";
        String simOperator = "";
        if (app.getTerminals() != null && !app.getTerminals().isEmpty()) {
            List<String> serials = new ArrayList<>();
            for (Terminal t : app.getTerminals()) {
                if (t.getPosMachine() != null) {
                    if (t.getPosMachine().getSerialNumber() != null && !t.getPosMachine().getSerialNumber().isBlank()) {
                        String sn = t.getPosMachine().getSerialNumber().trim();
                        if (!serials.contains(sn)) {
                            serials.add(sn);
                        }
                    }
                    if ("WIZAR".equals(brand) && t.getPosMachine().getBrand() != null && !t.getPosMachine().getBrand().isBlank()) {
                        brand = t.getPosMachine().getBrand().trim();
                    }
                    if (simOperator.isEmpty() && t.getPosMachine().getAllocatedSimCard() != null
                            && t.getPosMachine().getAllocatedSimCard().getOperator() != null) {
                        simOperator = t.getPosMachine().getAllocatedSimCard().getOperator().trim().toUpperCase();
                    }
                }
            }
            serialNo = String.join(", ", serials);
        }

        boolean simGp = simOperator.contains("GP") || simOperator.contains("GRAMEEN");
        boolean simBlink = simOperator.contains("BLINK") || simOperator.contains("BANGLALINK");
        boolean simRobi = simOperator.contains("ROBI");
        boolean simAirtel = simOperator.contains("AIRTEL");
        boolean simTeletalk = simOperator.contains("TELETALK");

        BqrApplicationStatusHistory authHistory = statusHistoryRepository
                .findFirstByApplicationIdAndActionOrderByChangedAtDesc(applicationId, "AUTHORIZE_BRANCH");
        BqrApplicationStatusHistory approveHistory = statusHistoryRepository
                .findFirstByApplicationIdAndActionOrderByChangedAtDesc(applicationId, "APPROVE");

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String checkerName = null;
        String checkerDesig = null;
        String checkerDept = null;
        String checkerDate = null;
        if (authHistory != null && authHistory.getChangedBy() != null) {
            checkerName = authHistory.getChangedBy().getFullName();
            checkerDesig = authHistory.getChangedBy().getRole() != null
                    ? authHistory.getChangedBy().getRole().getName().replace("ROLE_", "").replace("_", " ")
                    : "Branch Checker";
            String rawBranchName = app.getBranch() != null && app.getBranch().getBranchName() != null
                    ? app.getBranch().getBranchName().trim()
                    : "Branch";
            checkerDept = rawBranchName.toLowerCase(Locale.ROOT).endsWith("branch")
                    ? rawBranchName
                    : rawBranchName + " Branch";
            checkerDate = authHistory.getChangedAt() != null ? authHistory.getChangedAt().format(dateFmt) : null;
        }

        String approverName = null;
        String approverDesig = null;
        String approverDept = null;
        String approverDate = null;
        if (approveHistory != null && approveHistory.getChangedBy() != null) {
            approverName = approveHistory.getChangedBy().getFullName();
            approverDesig = approveHistory.getChangedBy().getRole() != null
                    ? approveHistory.getChangedBy().getRole().getName().replace("ROLE_", "").replace("_", " ")
                    : "POS Administrator";
            approverDept = "Card Division";
            approverDate = approveHistory.getChangedAt() != null ? approveHistory.getChangedAt().format(dateFmt) : null;
        }

        String deploymentDate = approverDate != null ? approverDate
                : (app.getAgreementDate() != null ? app.getAgreementDate().format(dateFmt) : LocalDate.now().format(dateFmt));

        String paymentName = app.getOutletName() != null && !app.getOutletName().isBlank()
                ? app.getOutletName()
                : (app.getAccountName() != null ? app.getAccountName() : app.getMerchantName());

        String settlementBankName = (isEftn && app.getBankName() != null && !app.getBankName().isBlank())
                ? app.getBankName().trim()
                : "Uttara Bank PLC";

        String routing = app.getRoutingNo() != null && !app.getRoutingNo().isBlank()
                ? app.getRoutingNo()
                : "";

        String branchName = app.getBankBranch() != null && !app.getBankBranch().isBlank()
                ? app.getBankBranch()
                : (app.getBranch() != null ? app.getBranch().getBranchName() : "");

        String mcc = app.getMerchantCategoryCode() != null && !app.getMerchantCategoryCode().isBlank()
                ? app.getMerchantCategoryCode()
                : (primaryTerminal != null ? primaryTerminal.getMcc() : "");

        ItclConfigurationFormDto dto = ItclConfigurationFormDto.builder()
                .applicationId(app.getId())
                .applicationNo(app.getApplicationNo())
                .status(app.getStatus().name())
                .bankName("Uttara Bank PLC")
                .merchantName(app.getMerchantName())
                .merchantAddress(app.getOutletAddress() != null && !app.getOutletAddress().isBlank() ? app.getOutletAddress() : app.getContactAddress())
                .city(app.getDistrict() != null ? app.getDistrict() : (app.getDistrictRef() != null ? app.getDistrictRef().getDistrictName() : ""))
                .postalCode(app.getPostalCode() != null ? app.getPostalCode() : "")
                .telephoneMobile(app.getContactNo() != null ? app.getContactNo() : "")
                .email(app.getEmail() != null ? app.getEmail() : "")
                .ownerName(app.getOwnerName() != null ? app.getOwnerName() : "")
                .contactPersonName(app.getContactPersonName() != null && !app.getContactPersonName().isBlank() ? app.getContactPersonName() : app.getOwnerName())
                .contactPersonPhone(app.getContactPersonPhone() != null && !app.getContactPersonPhone().isBlank() ? app.getContactPersonPhone() : app.getContactNo())
                .mid("")
                .tid("")
                .numberOfTerminals(numTerminals)
                .mccCode(mcc)
                .mdrPercent(mdr)
                .terminalTypeBdt(true)
                .terminalTypeUsd(false)
                .paymentName(paymentName)
                .paymentModeOwnAccount(isOwnAccount)
                .paymentModePayorder(isPayorder)
                .paymentModeEftn(isEftn)
                .settlementBankName(settlementBankName)
                .settlementPaymentName(app.getAccountName() != null ? app.getAccountName() : app.getMerchantName())
                .settlementAccountNumber(app.getSettlementAccount() != null ? app.getSettlementAccount() : "")
                .settlementRoutingNumber(routing)
                .settlementBranchName(branchName)
                .simGp(simGp)
                .simBlink(simBlink)
                .simRobi(simRobi)
                .simAirtel(simAirtel)
                .simTeletalk(simTeletalk)
                .terminalBrand(brand)
                .terminalSerialNo(serialNo)
                .networkOnus(true)
                .networkQcash(true)
                .networkVisa(true)
                .networkMc(true)
                .networkNpsb(true)
                .capMagneticStripe(true)
                .capChipReader(true)
                .capContactless(true)
                .pinMandatory(false)
                .pinAndWithoutPin(true)
                .deploymentDate(deploymentDate)
                .checkerName(checkerName)
                .checkerDesignation(checkerDesig)
                .checkerDepartment(checkerDept)
                .checkerDate(checkerDate)
                .approverName(approverName)
                .approverDesignation(approverDesig)
                .approverDepartment(approverDept)
                .approverDate(approverDate)
                .build();

        ItclFormOverride override = itclFormOverrideRepository.findByApplicationId(applicationId).orElse(null);
        if (override != null) {
            applyItclFormOverride(dto, override);
        }
        return dto;
    }

    @Override
    @Transactional
    public void saveItclConfigurationFormEdits(Long applicationId, ItclConfigurationFormDto formDto, User currentUser) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found with id: " + applicationId));

        ItclFormOverride override = itclFormOverrideRepository.findByApplicationId(applicationId)
                .orElseGet(() -> ItclFormOverride.builder().applicationId(app.getId()).build());

        // NOTE: Merchant Info (Sl. No 1-10) and Terminal Info (Sl. No 7-9) are read-only and intentionally NOT persisted.
        override.setMid(trimToNull(formDto.getMid()));
        override.setTid(trimToNull(formDto.getTid()));
        override.setNumberOfTerminals(formDto.getNumberOfTerminals() != null && formDto.getNumberOfTerminals() > 0
                ? formDto.getNumberOfTerminals() : 1);
        override.setMccCode(trimToNull(formDto.getMccCode()));
        override.setMdrPercent(trimToNull(formDto.getMdrPercent()));
        override.setTerminalTypeBdt(formDto.isTerminalTypeBdt());
        override.setTerminalTypeUsd(formDto.isTerminalTypeUsd());

        override.setSimGp(formDto.isSimGp());
        override.setSimBlink(formDto.isSimBlink());
        override.setSimRobi(formDto.isSimRobi());
        override.setSimAirtel(formDto.isSimAirtel());
        override.setSimTeletalk(formDto.isSimTeletalk());
        override.setTerminalBrand(trimToNull(formDto.getTerminalBrand()));
        override.setTerminalSerialNo(trimToNull(formDto.getTerminalSerialNo()));

        override.setNetworkOnus(formDto.isNetworkOnus());
        override.setNetworkQcash(formDto.isNetworkQcash());
        override.setNetworkVisa(formDto.isNetworkVisa());
        override.setNetworkMc(formDto.isNetworkMc());
        override.setNetworkNpsb(formDto.isNetworkNpsb());

        override.setCapMagneticStripe(formDto.isCapMagneticStripe());
        override.setCapChipReader(formDto.isCapChipReader());
        override.setCapContactless(formDto.isCapContactless());

        override.setPinMandatory(formDto.isPinMandatory());
        override.setPinAndWithoutPin(formDto.isPinAndWithoutPin());
        override.setDeploymentDate(trimToNull(formDto.getDeploymentDate()));

        override.setUpdatedAt(LocalDateTime.now());
        override.setUpdatedBy(currentUser != null ? currentUser.getUsername() : "SYSTEM");

        itclFormOverrideRepository.save(override);

        if (currentUser != null) {
            auditService.log(
                    currentUser.getUsername(),
                    "UPDATE_ITCL_FORM",
                    "Application",
                    String.valueOf(app.getId()),
                    "Updated ITCL Configuration Form for application " + app.getApplicationNo()
            );
        }
    }

    private void applyItclFormOverride(ItclConfigurationFormDto dto, ItclFormOverride override) {
        if (override.getMid() != null) dto.setMid(override.getMid());
        if (override.getTid() != null) dto.setTid(override.getTid());
        if (override.getNumberOfTerminals() != null) dto.setNumberOfTerminals(override.getNumberOfTerminals());
        if (override.getMccCode() != null) dto.setMccCode(override.getMccCode());
        if (override.getMdrPercent() != null) dto.setMdrPercent(override.getMdrPercent());
        if (override.getTerminalTypeBdt() != null) dto.setTerminalTypeBdt(override.getTerminalTypeBdt());
        if (override.getTerminalTypeUsd() != null) dto.setTerminalTypeUsd(override.getTerminalTypeUsd());

        if (override.getSimGp() != null) dto.setSimGp(override.getSimGp());
        if (override.getSimBlink() != null) dto.setSimBlink(override.getSimBlink());
        if (override.getSimRobi() != null) dto.setSimRobi(override.getSimRobi());
        if (override.getSimAirtel() != null) dto.setSimAirtel(override.getSimAirtel());
        if (override.getSimTeletalk() != null) dto.setSimTeletalk(override.getSimTeletalk());
        if (override.getTerminalBrand() != null) dto.setTerminalBrand(override.getTerminalBrand());
        if (override.getTerminalSerialNo() != null) dto.setTerminalSerialNo(override.getTerminalSerialNo());

        if (override.getNetworkOnus() != null) dto.setNetworkOnus(override.getNetworkOnus());
        if (override.getNetworkQcash() != null) dto.setNetworkQcash(override.getNetworkQcash());
        if (override.getNetworkVisa() != null) dto.setNetworkVisa(override.getNetworkVisa());
        if (override.getNetworkMc() != null) dto.setNetworkMc(override.getNetworkMc());
        if (override.getNetworkNpsb() != null) dto.setNetworkNpsb(override.getNetworkNpsb());

        if (override.getCapMagneticStripe() != null) dto.setCapMagneticStripe(override.getCapMagneticStripe());
        if (override.getCapChipReader() != null) dto.setCapChipReader(override.getCapChipReader());
        if (override.getCapContactless() != null) dto.setCapContactless(override.getCapContactless());

        if (override.getPinMandatory() != null) dto.setPinMandatory(override.getPinMandatory());
        if (override.getPinAndWithoutPin() != null) dto.setPinAndWithoutPin(override.getPinAndWithoutPin());
        if (override.getDeploymentDate() != null) dto.setDeploymentDate(override.getDeploymentDate());
    }

    private String trimToNull(String val) {
        if (val == null) return null;
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream generateItclConfigurationFormPdf(Long applicationId) {
        ItclConfigurationFormDto dto = getItclConfigurationFormData(applicationId);

        if (cachedItclLogoUri == null) {
            cachedItclLogoUri = loadDataUri("static/images/itcl/itcl-logo.png");
        }
        if (cachedQcashLogoUri == null) {
            cachedQcashLogoUri = loadDataUri("static/images/itcl/qcash-pso-logo.png");
        }
        if (cachedWatermarkUri == null) {
            cachedWatermarkUri = loadDataUri("static/images/itcl/itcl-watermark.png");
        }
        if (cachedCheckmarkUri == null) {
            cachedCheckmarkUri = buildCheckmarkDataUri();
        }

        Context context = new Context(Locale.ENGLISH);
        context.setVariable("form", dto);
        context.setVariable("itclLogoUri", cachedItclLogoUri);
        context.setVariable("qcashLogoUri", cachedQcashLogoUri);
        context.setVariable("watermarkUri", cachedWatermarkUri);
        context.setVariable("checkmarkUri", cachedCheckmarkUri);

        String html = templateEngine.process("export/itcl-pos-configuration-form-pdf", context);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new BusinessException("Failed to generate ITCL POS Configuration Form PDF: " + e.getMessage());
        }
    }

    private String loadDataUri(String resourcePath) {
        try (InputStream in = new ClassPathResource(resourcePath).getInputStream()) {
            byte[] bytes = in.readAllBytes();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            throw new BusinessException("Failed to load ITCL form asset '" + resourcePath + "': " + e.getMessage());
        }
    }

    private String buildCheckmarkDataUri() {
        int size = 36;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = image.createGraphics();
        try {
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(java.awt.Color.BLACK);
            g2d.setStroke(new java.awt.BasicStroke(4.2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2d.drawLine(8, 19, 15, 26);
            g2d.drawLine(15, 26, 28, 10);
        } finally {
            g2d.dispose();
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            javax.imageio.ImageIO.write(image, "png", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new BusinessException("Failed to build checkmark image: " + e.getMessage());
        }
    }
}
