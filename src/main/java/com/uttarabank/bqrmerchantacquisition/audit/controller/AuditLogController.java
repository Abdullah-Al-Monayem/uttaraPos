package com.uttarabank.bqrmerchantacquisition.audit.controller;

import com.uttarabank.bqrmerchantacquisition.audit.domain.AuditLog;
import com.uttarabank.bqrmerchantacquisition.audit.dto.AuditFilterDTO;
import com.uttarabank.bqrmerchantacquisition.audit.dto.AuditMetricsDTO;
import com.uttarabank.bqrmerchantacquisition.audit.repository.AuditLogRepository;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.dashboard.service.DashboardService;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.ErrorMessageUtil;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/audit")
@PreAuthorize("hasAnyAuthority('AUDIT_VIEW', 'ADMIN', 'ROLE_ADMIN', 'AUDITOR', 'ROLE_AUDITOR')")
public class AuditLogController {

    private final AuditService auditService;
    private final AuditLogRepository auditLogRepository;
    private final DashboardService dashboardService;

    public AuditLogController(AuditService auditService,
                              AuditLogRepository auditLogRepository,
                              DashboardService dashboardService) {
        this.auditService = auditService;
        this.auditLogRepository = auditLogRepository;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String auditDashboard(@ModelAttribute("filter") AuditFilterDTO filter,
                                 @RequestParam(value = "page", defaultValue = "0") int page,
                                 @RequestParam(value = "size", defaultValue = "15") String sizeParam,
                                 Model model) {
        int pageSize = 15;
        boolean isAll = false;
        if ("all".equalsIgnoreCase(sizeParam)) {
            pageSize = 50; // Initial batch for instant lazy load
            isAll = true;
        } else {
            try {
                pageSize = Integer.parseInt(sizeParam);
                if (pageSize <= 0) pageSize = 15;
            } catch (NumberFormatException e) {
                pageSize = 15;
            }
        }

        filter.setPage(isAll ? 0 : page);
        filter.setSize(isAll ? "all" : String.valueOf(pageSize));

        int targetPage = isAll ? 0 : Math.max(0, page);
        Pageable pageable = PageRequest.of(targetPage, pageSize, Sort.by(Sort.Direction.DESC, "timestamp"));
        Page<AuditLog> auditLogs = auditService.getLogs(filter, pageable);

        if (!isAll && targetPage >= auditLogs.getTotalPages() && auditLogs.getTotalPages() > 0) {
            targetPage = 0;
            pageable = PageRequest.of(0, pageSize, Sort.by(Sort.Direction.DESC, "timestamp"));
            auditLogs = auditService.getLogs(filter, pageable);
        }

        long totalElements = auditLogs.getTotalElements();
        long startItem = totalElements == 0 ? 0 : (isAll ? 1 : ((long) auditLogs.getNumber() * pageSize) + 1);
        long endItem = isAll ? Math.min(pageSize, totalElements) : Math.min((long) (auditLogs.getNumber() + 1) * pageSize, totalElements);

        AuditMetricsDTO metrics = auditService.getMetrics();

        User currentUser = dashboardService.getCurrentUser();
        if (currentUser != null) {
            model.addAttribute("username", currentUser.getUsername());
            model.addAttribute("role", currentUser.getRole() != null ? currentUser.getRole().getName() : "ADMIN");
        }

        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("currentPage", auditLogs.getNumber());
        model.addAttribute("totalPages", auditLogs.getTotalPages());
        model.addAttribute("totalElements", totalElements);
        model.addAttribute("startItem", startItem);
        model.addAttribute("endItem", endItem);
        model.addAttribute("pageSize", isAll ? "all" : String.valueOf(pageSize));
        model.addAttribute("isAll", isAll);
        model.addAttribute("metrics", metrics);
        model.addAttribute("filter", filter);
        model.addAttribute("activeMenu", "audit-logs");

        return "audit/index";
    }

    @GetMapping("/api/logs")
    @ResponseBody
    public ResponseEntity<Page<AuditLog>> getAuditLogsApi(
            @ModelAttribute("filter") AuditFilterDTO filter,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "50") int size) {
        int targetPage = Math.max(0, page);
        int targetSize = Math.min(Math.max(1, size), 100);
        Pageable pageable = PageRequest.of(targetPage, targetSize, Sort.by(Sort.Direction.DESC, "timestamp"));
        Page<AuditLog> logs = auditService.getLogs(filter, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/export")
    public Object exportAuditLogs(@ModelAttribute AuditFilterDTO filter, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            String username = currentUser != null ? currentUser.getUsername() : "SYSTEM";

            ByteArrayInputStream stream = auditService.exportToExcel(filter);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "Audit_Trail_Report_" + timestamp + ".xlsx";

            auditService.log(username, "EXPORT_AUDIT_LOGS", "Audit", "ALL", "Exported filtered audit trail logs to Excel");

            InputStreamResource resource = new InputStreamResource(stream);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(resource);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/audit";
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<AuditLog> getAuditDetail(@PathVariable("id") Long id) {
        return auditLogRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
