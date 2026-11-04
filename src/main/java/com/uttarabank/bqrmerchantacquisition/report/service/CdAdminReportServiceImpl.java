package com.uttarabank.bqrmerchantacquisition.report.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.report.dto.CdAdminReportRow;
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
public class CdAdminReportServiceImpl implements CdAdminReportService {

    static {
        com.openhtmltopdf.util.XRLog.setLoggingEnabled(false);
    }

    private static final DateTimeFormatter GENERATED_ON_FORMAT = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);

    private final UserRepository userRepository;
    private final BqrApplicationStatusHistoryRepository statusHistoryRepository;
    private final TemplateEngine templateEngine;

    public CdAdminReportServiceImpl(UserRepository userRepository,
                                     BqrApplicationStatusHistoryRepository statusHistoryRepository,
                                     TemplateEngine templateEngine) {
        this.userRepository = userRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.templateEngine = templateEngine;
    }

    @Override
    public List<CdAdminReportRow> getReportRows(YearMonth period) {
        return buildRows(period);
    }

    @Override
    public CdAdminReportRow getReportTotals(List<CdAdminReportRow> rows) {
        return buildTotals(rows);
    }

    @Override
    public ByteArrayInputStream generatePdf(YearMonth period, User generatedBy) {
        List<CdAdminReportRow> rows = buildRows(period);
        CdAdminReportRow totals = buildTotals(rows);

        Context context = new Context(Locale.ENGLISH);
        context.setVariable("logoDataUri", loadLogoDataUri());
        context.setVariable("periodLabel", period.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + period.getYear());
        context.setVariable("divisionName", "Information & Communication Technology (ICT) Division");
        context.setVariable("dispatchNo", "UBPLC/ICT/" + LocalDate.now().getYear() + "/");
        context.setVariable("generatedOn", LocalDate.now().format(GENERATED_ON_FORMAT));
        context.setVariable("generatedByName", generatedBy != null ? generatedBy.getFullName() : "System");
        context.setVariable("rows", rows);
        context.setVariable("totals", totals);

        String html = templateEngine.process("report/cd-admin-pdf", context);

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
        List<CdAdminReportRow> rows = buildRows(period);
        CdAdminReportRow totals = buildTotals(rows);
        String dispatchNo = "UBPLC/ICT/" + LocalDate.now().getYear() + "/";
        String periodLabel = period.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + period.getYear();

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("CD Admin Performance");
            sheet.setDisplayGridlines(true);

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
            cReport.setCellValue("CD Admin Performance Report — " + periodLabel);
            cReport.setCellStyle(subTitleStyle);

            org.apache.poi.xssf.usermodel.XSSFRow rMeta = sheet.createRow(rowIdx++);
            org.apache.poi.xssf.usermodel.XSSFCell cMeta = rMeta.createCell(0);
            cMeta.setCellValue("Ref: " + dispatchNo + "  |  Generated On: " + LocalDate.now().format(GENERATED_ON_FORMAT) + "  |  Generated By: " + (generatedBy != null ? generatedBy.getFullName() : "System"));
            cMeta.setCellStyle(metaStyle);

            rowIdx++;

            String[] headers = {"SL", "Employee ID", "CD Admin Name", "Approved (This Month)", "Rejected (This Month)", "QR Uploaded (This Month)", "Approved (All Time)", "Rejected (All Time)", "QR Uploaded (All Time)", "Total Actions (All Time)"};
            org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(rowIdx++);
            headerRow.setHeightInPoints(26);

            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.xssf.usermodel.XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int sl = 1;
            for (CdAdminReportRow row : rows) {
                org.apache.poi.xssf.usermodel.XSSFRow dataRow = sheet.createRow(rowIdx++);
                dataRow.setHeightInPoints(19);

                org.apache.poi.xssf.usermodel.XSSFCell c0 = dataRow.createCell(0);
                c0.setCellValue(sl++);
                c0.setCellStyle(dataTextCenter);

                org.apache.poi.xssf.usermodel.XSSFCell c1 = dataRow.createCell(1);
                c1.setCellValue(row.getEmployeeId());
                c1.setCellStyle(dataTextCenter);

                org.apache.poi.xssf.usermodel.XSSFCell c2 = dataRow.createCell(2);
                c2.setCellValue(row.getFullName());
                c2.setCellStyle(dataTextLeft);

                org.apache.poi.xssf.usermodel.XSSFCell c3 = dataRow.createCell(3);
                c3.setCellValue(row.getApprovedThisMonth());
                c3.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c4 = dataRow.createCell(4);
                c4.setCellValue(row.getRejectedThisMonth());
                c4.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c5 = dataRow.createCell(5);
                c5.setCellValue(row.getQrUploadedThisMonth());
                c5.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c6 = dataRow.createCell(6);
                c6.setCellValue(row.getApprovedAllTime());
                c6.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c7 = dataRow.createCell(7);
                c7.setCellValue(row.getRejectedAllTime());
                c7.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c8 = dataRow.createCell(8);
                c8.setCellValue(row.getQrUploadedAllTime());
                c8.setCellStyle(dataNumRight);

                org.apache.poi.xssf.usermodel.XSSFCell c9 = dataRow.createCell(9);
                c9.setCellValue(row.getTotalActionsAllTime());
                c9.setCellStyle(dataNumRight);
            }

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
            totC3.setCellValue(totals.getApprovedThisMonth());
            totC3.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC4 = totRow.createCell(4);
            totC4.setCellValue(totals.getRejectedThisMonth());
            totC4.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC5 = totRow.createCell(5);
            totC5.setCellValue(totals.getQrUploadedThisMonth());
            totC5.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC6 = totRow.createCell(6);
            totC6.setCellValue(totals.getApprovedAllTime());
            totC6.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC7 = totRow.createCell(7);
            totC7.setCellValue(totals.getRejectedAllTime());
            totC7.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC8 = totRow.createCell(8);
            totC8.setCellValue(totals.getQrUploadedAllTime());
            totC8.setCellStyle(totalNumStyle);

            org.apache.poi.xssf.usermodel.XSSFCell totC9 = totRow.createCell(9);
            totC9.setCellValue(totals.getTotalActionsAllTime());
            totC9.setCellStyle(totalNumStyle);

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

    private List<CdAdminReportRow> buildRows(YearMonth period) {
        LocalDateTime start = period.atDay(1).atStartOfDay();
        LocalDateTime end = period.plusMonths(1).atDay(1).atStartOfDay();

        List<User> cdAdmins = userRepository.findCdAdmins();

        Map<Long, Long> approvedAllTimeByUser = toMap(
                statusHistoryRepository.countDistinctApplicationsByActionGroupedByUser("APPROVE"));
        Map<Long, Long> rejectedAllTimeByUser = toMap(
                statusHistoryRepository.countDistinctApplicationsByActionGroupedByUser("REJECT"));
        Map<Long, Long> qrUploadedAllTimeByUser = toMap(
                statusHistoryRepository.countDistinctApplicationsByActionGroupedByUser("QR_CODE_UPLOADED"));
        Map<Long, Long> approvedThisMonthByUser = toMap(
                statusHistoryRepository.countDistinctApplicationsByActionInPeriodGroupedByUser("APPROVE", start, end));
        Map<Long, Long> rejectedThisMonthByUser = toMap(
                statusHistoryRepository.countDistinctApplicationsByActionInPeriodGroupedByUser("REJECT", start, end));
        Map<Long, Long> qrUploadedThisMonthByUser = toMap(
                statusHistoryRepository.countDistinctApplicationsByActionInPeriodGroupedByUser("QR_CODE_UPLOADED", start, end));

        List<CdAdminReportRow> rows = new ArrayList<>();
        for (User user : cdAdmins) {
            Long id = user.getId();
            rows.add(CdAdminReportRow.builder()
                    .employeeId(user.getEmployeeId())
                    .fullName(user.getFullName())
                    .approvedAllTime(approvedAllTimeByUser.getOrDefault(id, 0L))
                    .rejectedAllTime(rejectedAllTimeByUser.getOrDefault(id, 0L))
                    .qrUploadedAllTime(qrUploadedAllTimeByUser.getOrDefault(id, 0L))
                    .approvedThisMonth(approvedThisMonthByUser.getOrDefault(id, 0L))
                    .rejectedThisMonth(rejectedThisMonthByUser.getOrDefault(id, 0L))
                    .qrUploadedThisMonth(qrUploadedThisMonthByUser.getOrDefault(id, 0L))
                    .build());
        }
        return rows;
    }

    private CdAdminReportRow buildTotals(List<CdAdminReportRow> rows) {
        long approvedAllTime = 0, rejectedAllTime = 0, qrUploadedAllTime = 0;
        long approvedThisMonth = 0, rejectedThisMonth = 0, qrUploadedThisMonth = 0;
        for (CdAdminReportRow row : rows) {
            approvedAllTime += row.getApprovedAllTime();
            rejectedAllTime += row.getRejectedAllTime();
            qrUploadedAllTime += row.getQrUploadedAllTime();
            approvedThisMonth += row.getApprovedThisMonth();
            rejectedThisMonth += row.getRejectedThisMonth();
            qrUploadedThisMonth += row.getQrUploadedThisMonth();
        }
        return CdAdminReportRow.builder()
                .employeeId("").fullName("Total")
                .approvedAllTime(approvedAllTime).rejectedAllTime(rejectedAllTime).qrUploadedAllTime(qrUploadedAllTime)
                .approvedThisMonth(approvedThisMonth).rejectedThisMonth(rejectedThisMonth).qrUploadedThisMonth(qrUploadedThisMonth)
                .build();
    }

    private Map<Long, Long> toMap(List<Object[]> rows) {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            map.put((Long) row[0], (Long) row[1]);
        }
        return map;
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
