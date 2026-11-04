package com.uttarabank.bqrmerchantacquisition.report.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.report.domain.ReportDispatchLog;
import com.uttarabank.bqrmerchantacquisition.report.dto.BranchMonthlyReportRow;
import com.uttarabank.bqrmerchantacquisition.report.repository.ReportDispatchLogRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class BranchMonthlyReportServiceImpl implements BranchMonthlyReportService {

    static {
        com.openhtmltopdf.util.XRLog.setLoggingEnabled(false);
    }

    private static final String REPORT_TYPE = "BRANCH_MONTHLY";
    private static final DateTimeFormatter GENERATED_ON_FORMAT = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);

    private final BranchRepository branchRepository;
    private final ApplicationRepository applicationRepository;
    private final BqrApplicationStatusHistoryRepository statusHistoryRepository;
    private final ReportDispatchLogRepository reportDispatchLogRepository;
    private final TemplateEngine templateEngine;

    public BranchMonthlyReportServiceImpl(BranchRepository branchRepository,
                                           ApplicationRepository applicationRepository,
                                           BqrApplicationStatusHistoryRepository statusHistoryRepository,
                                           ReportDispatchLogRepository reportDispatchLogRepository,
                                           TemplateEngine templateEngine) {
        this.branchRepository = branchRepository;
        this.applicationRepository = applicationRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.reportDispatchLogRepository = reportDispatchLogRepository;
        this.templateEngine = templateEngine;
    }

    @Override
    public List<BranchMonthlyReportRow> getReportRows(YearMonth period) {
        return buildRows(period);
    }

    @Override
    public BranchMonthlyReportRow getReportTotals(List<BranchMonthlyReportRow> rows) {
        return buildTotals(rows);
    }

    @Override
    public ByteArrayInputStream generatePdf(YearMonth period, User generatedBy) {
        List<BranchMonthlyReportRow> rows = buildRows(period);
        BranchMonthlyReportRow totals = buildTotals(rows);
        String dispatchNo = generateDispatchNo(generatedBy);

        Context context = new Context(Locale.ENGLISH);
        context.setVariable("logoDataUri", loadLogoDataUri());
        context.setVariable("periodLabel", period.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + period.getYear());
        context.setVariable("divisionName", "Information & Communication Technology (ICT) Division");
        context.setVariable("dispatchNo", dispatchNo);
        context.setVariable("generatedOn", LocalDate.now().format(GENERATED_ON_FORMAT));
        context.setVariable("generatedByName", generatedBy != null ? generatedBy.getFullName() : "System");
        context.setVariable("rows", rows);
        context.setVariable("totals", totals);

        String html = templateEngine.process("report/branch-monthly-pdf", context);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new BusinessException("Failed to generate report PDF: " + e.getMessage());
        }
    }

    @Override
    public ByteArrayInputStream generateExcel(YearMonth period, User generatedBy) {
        List<BranchMonthlyReportRow> rows = buildRows(period);
        BranchMonthlyReportRow totals = buildTotals(rows);
        String dispatchNo = generateDispatchNo(generatedBy);
        String periodLabel = period.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + period.getYear();

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("Branch Performance");
            sheet.setDisplayGridlines(true);

            // Create fonts
            org.apache.poi.xssf.usermodel.XSSFFont titleFont = workbook.createFont();
            titleFont.setFontName("Arial");
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setBold(true);
            titleFont.setColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 0, (byte) 106, (byte) 78}, null));

            org.apache.poi.xssf.usermodel.XSSFFont subTitleFont = workbook.createFont();
            subTitleFont.setFontName("Arial");
            subTitleFont.setFontHeightInPoints((short) 11);
            subTitleFont.setBold(true);
            subTitleFont.setColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 80, (byte) 90, (byte) 85}, null));

            org.apache.poi.xssf.usermodel.XSSFFont metaFont = workbook.createFont();
            metaFont.setFontName("Arial");
            metaFont.setFontHeightInPoints((short) 9.5);
            metaFont.setColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 100, (byte) 110, (byte) 105}, null));

            org.apache.poi.xssf.usermodel.XSSFFont headerFont = workbook.createFont();
            headerFont.setFontName("Arial");
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setBold(true);
            headerFont.setColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 255, (byte) 255, (byte) 255}, null));

            org.apache.poi.xssf.usermodel.XSSFFont dataFont = workbook.createFont();
            dataFont.setFontName("Arial");
            dataFont.setFontHeightInPoints((short) 9.5);

            org.apache.poi.xssf.usermodel.XSSFFont totalFont = workbook.createFont();
            totalFont.setFontName("Arial");
            totalFont.setFontHeightInPoints((short) 10);
            totalFont.setBold(true);

            // Create styles
            org.apache.poi.xssf.usermodel.XSSFCellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT);

            org.apache.poi.xssf.usermodel.XSSFCellStyle subTitleStyle = workbook.createCellStyle();
            subTitleStyle.setFont(subTitleFont);
            subTitleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT);

            org.apache.poi.xssf.usermodel.XSSFCellStyle metaStyle = workbook.createCellStyle();
            metaStyle.setFont(metaFont);
            metaStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT);

            org.apache.poi.xssf.usermodel.XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 0, (byte) 106, (byte) 78}, null));
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
            headerStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.xssf.usermodel.XSSFCellStyle dataTextCenter = workbook.createCellStyle();
            dataTextCenter.setFont(dataFont);
            dataTextCenter.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            dataTextCenter.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataTextCenter.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataTextCenter.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataTextCenter.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.xssf.usermodel.XSSFCellStyle dataTextLeft = workbook.createCellStyle();
            dataTextLeft.setFont(dataFont);
            dataTextLeft.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT);
            dataTextLeft.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataTextLeft.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataTextLeft.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataTextLeft.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.xssf.usermodel.XSSFCellStyle dataNumRight = workbook.createCellStyle();
            dataNumRight.setFont(dataFont);
            dataNumRight.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT);
            dataNumRight.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataNumRight.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataNumRight.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataNumRight.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.xssf.usermodel.XSSFCellStyle dataRateRight = workbook.createCellStyle();
            dataRateRight.setFont(dataFont);
            dataRateRight.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT);
            dataRateRight.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataRateRight.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataRateRight.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataRateRight.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataRateRight.setDataFormat(workbook.createDataFormat().getFormat("0.0\"%\""));

            org.apache.poi.xssf.usermodel.XSSFCellStyle totalLabelStyle = workbook.createCellStyle();
            totalLabelStyle.setFont(totalFont);
            totalLabelStyle.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 232, (byte) 245, (byte) 233}, null));
            totalLabelStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            totalLabelStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT);
            totalLabelStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.DOUBLE);
            totalLabelStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.DOUBLE);
            totalLabelStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            totalLabelStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.xssf.usermodel.XSSFCellStyle totalNumStyle = workbook.createCellStyle();
            totalNumStyle.setFont(totalFont);
            totalNumStyle.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 232, (byte) 245, (byte) 233}, null));
            totalNumStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            totalNumStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT);
            totalNumStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.DOUBLE);
            totalNumStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.DOUBLE);
            totalNumStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            totalNumStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.xssf.usermodel.XSSFCellStyle totalRateStyle = workbook.createCellStyle();
            totalRateStyle.setFont(totalFont);
            totalRateStyle.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 232, (byte) 245, (byte) 233}, null));
            totalRateStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            totalRateStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT);
            totalRateStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.DOUBLE);
            totalRateStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.DOUBLE);
            totalRateStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            totalRateStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            totalRateStyle.setDataFormat(workbook.createDataFormat().getFormat("0.0\"%\""));

            // 1. Header rows
            int rowIdx = 0;
            org.apache.poi.xssf.usermodel.XSSFRow rTitle = sheet.createRow(rowIdx++);
            org.apache.poi.xssf.usermodel.XSSFCell cTitle = rTitle.createCell(0);
            cTitle.setCellValue("Uttara Bank PLC");
            cTitle.setCellStyle(titleStyle);

            org.apache.poi.xssf.usermodel.XSSFRow rDiv = sheet.createRow(rowIdx++);
            org.apache.poi.xssf.usermodel.XSSFCell cDiv = rDiv.createCell(0);
            cDiv.setCellValue("Information & Communication Technology (ICT) Division");
            cDiv.setCellStyle(subTitleStyle);

            org.apache.poi.xssf.usermodel.XSSFRow rReport = sheet.createRow(rowIdx++);
            org.apache.poi.xssf.usermodel.XSSFCell cReport = rReport.createCell(0);
            cReport.setCellValue("Branch-wise Monthly Report — " + periodLabel);
            cReport.setCellStyle(subTitleStyle);

            org.apache.poi.xssf.usermodel.XSSFRow rMeta = sheet.createRow(rowIdx++);
            org.apache.poi.xssf.usermodel.XSSFCell cMeta = rMeta.createCell(0);
            cMeta.setCellValue("Ref: " + dispatchNo + "  |  Generated On: " + LocalDate.now().format(GENERATED_ON_FORMAT) + "  |  Generated By: " + (generatedBy != null ? generatedBy.getFullName() : "System"));
            cMeta.setCellStyle(metaStyle);

            rowIdx++; // Blank spacing row

            // Table headers
            String[] headers = {"SL", "Branch Code", "Branch Name", "Submitted", "Approved", "Rejected", "Pending", "Total Terminals", "QR Delivered"};
            org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(rowIdx++);
            headerRow.setHeightInPoints(26);

            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.xssf.usermodel.XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int sl = 1;
            for (BranchMonthlyReportRow row : rows) {
                org.apache.poi.xssf.usermodel.XSSFRow dataRow = sheet.createRow(rowIdx++);
                dataRow.setHeightInPoints(19);

                org.apache.poi.xssf.usermodel.XSSFCell c0 = dataRow.createCell(0);
                c0.setCellValue(sl++);
                c0.setCellStyle(dataTextCenter);

                org.apache.poi.xssf.usermodel.XSSFCell c1 = dataRow.createCell(1);
                c1.setCellValue(row.getBranchCode());
                c1.setCellStyle(dataTextCenter);

                org.apache.poi.xssf.usermodel.XSSFCell c2 = dataRow.createCell(2);
                c2.setCellValue(row.getBranchName());
                c2.setCellStyle(dataTextLeft);

                org.apache.poi.xssf.usermodel.XSSFCell c3 = dataRow.createCell(3);
                c3.setCellValue(row.getSubmitted());
                c3.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c4 = dataRow.createCell(4);
                c4.setCellValue(row.getApproved());
                c4.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c5 = dataRow.createCell(5);
                c5.setCellValue(row.getRejected());
                c5.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c6 = dataRow.createCell(6);
                c6.setCellValue(row.getPending());
                c6.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c7 = dataRow.createCell(7);
                c7.setCellValue(row.getTotalTerminals());
                c7.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c8 = dataRow.createCell(8);
                c8.setCellValue(row.getQrDownloaded());
                c8.setCellStyle(dataNumRight);
            }

            // Totals Row
            org.apache.poi.xssf.usermodel.XSSFRow totRow = sheet.createRow(rowIdx++);
            totRow.setHeightInPoints(22);

            org.apache.poi.xssf.usermodel.XSSFCell totLabel0 = totRow.createCell(0);
            totLabel0.setCellStyle(totalLabelStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totLabel1 = totRow.createCell(1);
            totLabel1.setCellStyle(totalLabelStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totLabel2 = totRow.createCell(2);
            totLabel2.setCellValue("Grand Total");
            totLabel2.setCellStyle(totalLabelStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC3 = totRow.createCell(3);
            totC3.setCellValue(totals.getSubmitted());
            totC3.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC4 = totRow.createCell(4);
            totC4.setCellValue(totals.getApproved());
            totC4.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC5 = totRow.createCell(5);
            totC5.setCellValue(totals.getRejected());
            totC5.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC6 = totRow.createCell(6);
            totC6.setCellValue(totals.getPending());
            totC6.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC7 = totRow.createCell(7);
            totC7.setCellValue(totals.getTotalTerminals());
            totC7.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC8 = totRow.createCell(8);
            totC8.setCellValue(totals.getQrDownloaded());
            totC8.setCellStyle(totalNumStyle);

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1200, 3200));
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new BusinessException("Failed to generate report Excel: " + e.getMessage());
        }
    }

    private List<BranchMonthlyReportRow> buildRows(YearMonth period) {
        LocalDateTime start = period.atDay(1).atStartOfDay();
        LocalDateTime end = period.plusMonths(1).atDay(1).atStartOfDay();

        List<Branch> branches = branchRepository.findByStatusTrue();

        Map<Long, Long> submittedByBranch = toMap(applicationRepository.countSubmittedGroupedByBranch(start, end));
        Map<Long, Long> approvedByBranch = toMap(statusHistoryRepository.countDistinctApplicationsByToStatusInPeriodGroupedByBranch(
                ApplicationStatus.APPROVED.name(), start, end));
        Map<Long, Long> rejectedByBranch = toMap(statusHistoryRepository.countDistinctApplicationsByToStatusInPeriodGroupedByBranch(
                ApplicationStatus.REJECTED.name(), start, end));
        Map<Long, Long> totalTerminalsByBranch = toMap(applicationRepository.countTerminalsForApplicationsInPeriodGroupedByBranch(start, end));
        Map<Long, Long> qrDownloadedByBranch = toMap(applicationRepository.countQrDownloadedTerminalsForApplicationsInPeriodGroupedByBranch(start, end));

        List<BranchMonthlyReportRow> rows = new ArrayList<>();
        for (Branch branch : branches) {
            if ("1180".equals(branch.getBranchCode()) || "Head Office".equalsIgnoreCase(branch.getBranchName())) {
                continue;
            }
            Long id = branch.getId();
            rows.add(BranchMonthlyReportRow.builder()
                    .branchCode(branch.getBranchCode())
                    .branchName(branch.getBranchName())
                    .submitted(submittedByBranch.getOrDefault(id, 0L))
                    .approved(approvedByBranch.getOrDefault(id, 0L))
                    .rejected(rejectedByBranch.getOrDefault(id, 0L))
                    .pending(applicationRepository.countByBranchIdAndStatus(id, ApplicationStatus.SUBMITTED))
                    .totalTerminals(totalTerminalsByBranch.getOrDefault(id, 0L))
                    .qrDownloaded(qrDownloadedByBranch.getOrDefault(id, 0L))
                    .build());
        }
        return rows;
    }

    private BranchMonthlyReportRow buildTotals(List<BranchMonthlyReportRow> rows) {
        BranchMonthlyReportRow.BranchMonthlyReportRowBuilder totals = BranchMonthlyReportRow.builder()
                .branchCode("").branchName("Total");
        long submitted = 0, approved = 0, rejected = 0, pending = 0, totalTerminals = 0, qrDownloaded = 0;
        for (BranchMonthlyReportRow row : rows) {
            submitted += row.getSubmitted();
            approved += row.getApproved();
            rejected += row.getRejected();
            pending += row.getPending();
            totalTerminals += row.getTotalTerminals();
            qrDownloaded += row.getQrDownloaded();
        }
        return totals.submitted(submitted).approved(approved).rejected(rejected)
                .pending(pending).totalTerminals(totalTerminals).qrDownloaded(qrDownloaded).build();
    }

    private Map<Long, Long> toMap(List<Object[]> rows) {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            map.put((Long) row[0], (Long) row[1]);
        }
        return map;
    }

    private String generateDispatchNo(User generatedBy) {
        int year = LocalDate.now().getYear();
        return "UBPLC/ICT/" + year + "/";
    }

    private String loadLogoDataUri() {
        try (InputStream in = new ClassPathResource("static/images/logo-dashboard.png").getInputStream()) {
            byte[] bytes = in.readAllBytes();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            throw new BusinessException("Failed to load report letterhead logo: " + e.getMessage());
        }
    }
}
