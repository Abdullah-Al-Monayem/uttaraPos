package com.uttarabank.bqrmerchantacquisition.export.controller;

import com.uttarabank.bqrmerchantacquisition.dashboard.service.DashboardService;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.ErrorMessageUtil;
import com.uttarabank.bqrmerchantacquisition.export.domain.ItclExportBatch;
import com.uttarabank.bqrmerchantacquisition.export.dto.BatchItemResponseDto;
import com.uttarabank.bqrmerchantacquisition.export.service.ItclExportService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.util.List;

@Controller
@RequestMapping("/export")
@PreAuthorize("hasAnyAuthority('ITCL_EXPORT', 'ADMIN', 'ROLE_ADMIN')")
public class ExportController {

    private final ItclExportService itclExportService;
    private final DashboardService dashboardService;

    public ExportController(ItclExportService itclExportService, DashboardService dashboardService) {
        this.itclExportService = itclExportService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String exportPage(@RequestParam(value = "tab", required = false, defaultValue = "generator") String tab, Model model) {
        // Normalise tab names
        String activeTab = "batches".equalsIgnoreCase(tab) || "list".equalsIgnoreCase(tab) ? "batches" : "generator";

        model.addAttribute("batches", itclExportService.getAllBatches());
        model.addAttribute("applications", itclExportService.getApprovedApplicationsForExport());
        model.addAttribute("applicationsCount", itclExportService.countApprovedApplicationsForExport());
        model.addAttribute("batchesCount", itclExportService.countAllBatches());

        model.addAttribute("activeTab", activeTab);
        model.addAttribute("activeMenu", "export-itcl");
        return "export/index";
    }

    @GetMapping("/batches")
    public String batchesPage(Model model) {
        return exportPage("batches", model);
    }

    @PostMapping({"/generate", "/itcl"})
    public String generateBatch(@RequestParam(value = "selectedIds", required = false) List<Long> selectedIds,
                                RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            ItclExportBatch batch = itclExportService.generateBatch(selectedIds, currentUser);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Batch " + batch.getFileId() + " generated successfully with " + batch.getTotalApplications()
                            + " application(s) and " + batch.getTotalTerminals() + " terminal(s)! You can download the Excel file anytime below.");
            return "redirect:/export?tab=batches";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/export?tab=generator";
        }
    }

    @GetMapping("/batches/{id}/download")
    public ResponseEntity<InputStreamResource> downloadBatchExcel(@PathVariable("id") Long id) {
        ItclExportBatch batch = itclExportService.getBatchById(id);
        ByteArrayInputStream stream = itclExportService.downloadBatchExcel(id);

        String filename = "ITCL_Batch_" + batch.getFileId() + ".xlsx";
        InputStreamResource resource = new InputStreamResource(stream);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }

    @GetMapping("/batches/{id}/items")
    @ResponseBody
    public ResponseEntity<List<BatchItemResponseDto>> getBatchItems(@PathVariable("id") Long id) {
        List<BatchItemResponseDto> items = itclExportService.getBatchItems(id);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/applications/{id}/itcl-form")
    public ResponseEntity<InputStreamResource> downloadItclFormForExport(@PathVariable("id") Long id) {
        var form = itclExportService.getItclConfigurationFormData(id);
        ByteArrayInputStream stream = itclExportService.generateItclConfigurationFormPdf(id);
        String filename = "ITCL_POS_Configuration_Form_" + form.getApplicationNo() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(stream));
    }
}

