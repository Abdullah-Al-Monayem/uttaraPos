package com.uttarabank.bqrmerchantacquisition.report.controller;

import com.uttarabank.bqrmerchantacquisition.dashboard.service.DashboardService;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.ErrorMessageUtil;
import com.uttarabank.bqrmerchantacquisition.report.dto.BranchMonthlyReportRow;
import com.uttarabank.bqrmerchantacquisition.report.dto.CdAdminReportRow;
import com.uttarabank.bqrmerchantacquisition.report.service.BranchMonthlyReportService;
import com.uttarabank.bqrmerchantacquisition.report.service.CdAdminReportService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/reports")
@PreAuthorize("hasAnyAuthority('REPORT_VIEW', 'REPORT_EXPORT', 'ADMIN', 'ROLE_ADMIN')")
public class ReportController {

    private final BranchMonthlyReportService branchMonthlyReportService;
    private final CdAdminReportService cdAdminReportService;
    private final DashboardService dashboardService;

    public ReportController(BranchMonthlyReportService branchMonthlyReportService,
                             CdAdminReportService cdAdminReportService,
                             DashboardService dashboardService) {
        this.branchMonthlyReportService = branchMonthlyReportService;
        this.cdAdminReportService = cdAdminReportService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String reportsIndex(Model model) {
        model.addAttribute("activeMenu", "reports");
        return "report/index";
    }

    @GetMapping("/branch-monthly")
    public String branchMonthlyForm(@RequestParam(value = "year", required = false) Integer year,
                                    @RequestParam(value = "month", required = false) Integer month,
                                    Model model) {
        YearMonth now = YearMonth.now();
        int currentYear = now.getYear();
        int systemStartYear = 2026;
        int selectedYear = (year != null && year >= systemStartYear && year <= currentYear + 10) ? year : currentYear;
        int selectedMonth = (month != null && month >= 1 && month <= 12) ? month : now.getMonthValue();
        YearMonth period = YearMonth.of(selectedYear, selectedMonth);

        List<String> monthNames = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            monthNames.add(java.time.Month.of(m).getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }

        int maxYear = Math.max(currentYear, selectedYear);
        List<Integer> availableYears = new ArrayList<>();
        for (int y = maxYear; y >= systemStartYear; y--) {
            availableYears.add(y);
        }

        List<BranchMonthlyReportRow> rows = branchMonthlyReportService.getReportRows(period);
        BranchMonthlyReportRow totals = branchMonthlyReportService.getReportTotals(rows);
        String periodLabel = period.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + period.getYear();

        model.addAttribute("activeMenu", "reports");
        model.addAttribute("selectedYear", selectedYear);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("periodLabel", periodLabel);
        model.addAttribute("monthNames", monthNames);
        model.addAttribute("availableYears", availableYears);
        model.addAttribute("rows", rows);
        model.addAttribute("totals", totals);
        return "report/branch-monthly";
    }

    @GetMapping("/branch-monthly/pdf")
    public Object branchMonthlyPdf(@RequestParam("year") int year,
                                    @RequestParam("month") int month,
                                    RedirectAttributes redirectAttributes) {
        try {
            YearMonth period = YearMonth.of(year, month);
            User currentUser = dashboardService.getCurrentUser();
            ByteArrayInputStream pdfStream = branchMonthlyReportService.generatePdf(period, currentUser);

            String filename = "Branch_Monthly_Report_" + period.format(DateTimeFormatter.ofPattern("yyyy-MM", Locale.ENGLISH)) + ".pdf";

            InputStreamResource resource = new InputStreamResource(pdfStream);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/reports/branch-monthly?year=" + year + "&month=" + month;
        }
    }

    @GetMapping("/branch-monthly/excel")
    public Object branchMonthlyExcel(@RequestParam("year") int year,
                                      @RequestParam("month") int month,
                                      RedirectAttributes redirectAttributes) {
        try {
            YearMonth period = YearMonth.of(year, month);
            User currentUser = dashboardService.getCurrentUser();
            ByteArrayInputStream excelStream = branchMonthlyReportService.generateExcel(period, currentUser);

            String filename = "Branch_Monthly_Report_" + period.format(DateTimeFormatter.ofPattern("yyyy-MM", Locale.ENGLISH)) + ".xlsx";

            InputStreamResource resource = new InputStreamResource(excelStream);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(resource);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/reports/branch-monthly?year=" + year + "&month=" + month;
        }
    }

    @GetMapping("/cd-admin")
    public String cdAdminForm(@RequestParam(value = "year", required = false) Integer year,
                               @RequestParam(value = "month", required = false) Integer month,
                               Model model) {
        YearMonth now = YearMonth.now();
        int currentYear = now.getYear();
        int systemStartYear = 2026;
        int selectedYear = (year != null && year >= systemStartYear && year <= currentYear + 10) ? year : currentYear;
        int selectedMonth = (month != null && month >= 1 && month <= 12) ? month : now.getMonthValue();
        YearMonth period = YearMonth.of(selectedYear, selectedMonth);

        List<String> monthNames = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            monthNames.add(java.time.Month.of(m).getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }

        int maxYear = Math.max(currentYear, selectedYear);
        List<Integer> availableYears = new ArrayList<>();
        for (int y = maxYear; y >= systemStartYear; y--) {
            availableYears.add(y);
        }

        List<CdAdminReportRow> rows = cdAdminReportService.getReportRows(period);
        CdAdminReportRow totals = cdAdminReportService.getReportTotals(rows);
        String periodLabel = period.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + period.getYear();

        model.addAttribute("activeMenu", "reports");
        model.addAttribute("selectedYear", selectedYear);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("periodLabel", periodLabel);
        model.addAttribute("monthNames", monthNames);
        model.addAttribute("availableYears", availableYears);
        model.addAttribute("rows", rows);
        model.addAttribute("totals", totals);
        return "report/cd-admin";
    }

    @GetMapping("/cd-admin/pdf")
    public Object cdAdminPdf(@RequestParam("year") int year,
                              @RequestParam("month") int month,
                              RedirectAttributes redirectAttributes) {
        try {
            YearMonth period = YearMonth.of(year, month);
            User currentUser = dashboardService.getCurrentUser();
            ByteArrayInputStream pdfStream = cdAdminReportService.generatePdf(period, currentUser);

            String filename = "CD_Admin_Performance_Report_" + period.format(DateTimeFormatter.ofPattern("yyyy-MM", Locale.ENGLISH)) + ".pdf";

            InputStreamResource resource = new InputStreamResource(pdfStream);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/reports/cd-admin?year=" + year + "&month=" + month;
        }
    }

    @GetMapping("/cd-admin/excel")
    public Object cdAdminExcel(@RequestParam("year") int year,
                                @RequestParam("month") int month,
                                RedirectAttributes redirectAttributes) {
        try {
            YearMonth period = YearMonth.of(year, month);
            User currentUser = dashboardService.getCurrentUser();
            ByteArrayInputStream excelStream = cdAdminReportService.generateExcel(period, currentUser);

            String filename = "CD_Admin_Performance_Report_" + period.format(DateTimeFormatter.ofPattern("yyyy-MM", Locale.ENGLISH)) + ".xlsx";

            InputStreamResource resource = new InputStreamResource(excelStream);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(resource);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/reports/cd-admin?year=" + year + "&month=" + month;
        }
    }
}
