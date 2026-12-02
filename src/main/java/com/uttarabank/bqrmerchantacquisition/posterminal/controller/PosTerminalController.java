package com.uttarabank.bqrmerchantacquisition.posterminal.controller;

import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryService;
import com.uttarabank.bqrmerchantacquisition.posterminal.dto.MerchantPosSummaryDto;
import com.uttarabank.bqrmerchantacquisition.posterminal.dto.PosTerminalViewDto;
import com.uttarabank.bqrmerchantacquisition.posterminal.service.PosTerminalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/pos-terminals")
@RequiredArgsConstructor
@Slf4j
public class PosTerminalController {

    private final PosTerminalService posTerminalService;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final InventoryService inventoryService;
    private final com.uttarabank.bqrmerchantacquisition.requisition.service.RequisitionService requisitionService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('POS_TERMINAL_VIEW', 'TERMINAL_MANAGE', 'POS_RECEIVE', 'POS_ACK_UPLOAD', 'POS_ACTIVATE', 'INVENTORY_MANAGE', 'QR_VIEW', 'APP_VIEW', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String index(
            @RequestParam(required = false) TerminalStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long branchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "terminals") String tab,
            Principal principal,
            Model model) {

        User user = resolveUser(principal);
        Long effectiveBranchId = branchId;
        boolean isBranchUser = false;
        String userBranchName = null;

        if (user != null && user.isBranchScoped() && user.getBranch() != null) {
            effectiveBranchId = (long) user.getBranch().getId();
            isBranchUser = true;
            userBranchName = user.getBranch().getBranchName();
        }

        Pageable pageable = PageRequest.of(page, 15, Sort.by("id").descending());
        Page<PosTerminalViewDto> terminals = posTerminalService.searchPosTerminals(effectiveBranchId, status, search, pageable);
        List<MerchantPosSummaryDto> merchantSummaries = posTerminalService.getMerchantPosSummaries(effectiveBranchId, search);
        Map<String, Object> stats = posTerminalService.getPosStats(effectiveBranchId);

        model.addAttribute("terminals", terminals);
        model.addAttribute("merchantSummaries", merchantSummaries);
        model.addAttribute("stats", stats);
        model.addAttribute("availableMachines", inventoryService.getAvailableMachines());
        model.addAttribute("statuses", TerminalStatus.values());
        model.addAttribute("branches", branchRepository.findByStatusTrue());
        model.addAttribute("isBranchUser", isBranchUser);
        model.addAttribute("userBranchName", userBranchName);
        model.addAttribute("selectedBranchId", effectiveBranchId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("search", search);
        model.addAttribute("activeTab", tab);
        model.addAttribute("activeMenu", "pos-terminals");

        return "posterminal/index";
    }

    @GetMapping("/branch-receive")
    @PreAuthorize("hasAnyAuthority('POS_RECEIVE', 'POS_ACK_UPLOAD', 'REQUISITION_RECEIVE', 'TERMINAL_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String branchReceive(
            @RequestParam(defaultValue = "pos") String tab,
            @RequestParam(defaultValue = "ALL") String stage,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "0") int rollPage,
            Principal principal,
            Model model) {

        User user = resolveUser(principal);
        Long effectiveBranchId = null;
        boolean isBranchUser = false;
        String userBranchName = null;

        if (user != null && user.isBranchScoped() && user.getBranch() != null) {
            effectiveBranchId = (long) user.getBranch().getId();
            isBranchUser = true;
            userBranchName = user.getBranch().getBranchName();
        }

        String normalizedStage = stage != null ? stage.trim().toUpperCase() : "ALL";
        List<TerminalStatus> filterStatuses = switch (normalizedStage) {
            case "DISPATCHED" -> List.of(TerminalStatus.DISPATCHED);
            case "RECEIVED_BY_BRANCH" -> List.of(TerminalStatus.RECEIVED_BY_BRANCH);
            case "ACKNOWLEDGMENT_UPLOADED" -> List.of(TerminalStatus.ACKNOWLEDGMENT_UPLOADED);
            case "QR_CODE_DOWNLOADED" -> List.of(TerminalStatus.QR_CODE_DOWNLOADED);
            case "ACTIONABLE" -> List.of(TerminalStatus.DISPATCHED, TerminalStatus.RECEIVED_BY_BRANCH);
            default -> List.of(
                    TerminalStatus.DISPATCHED,
                    TerminalStatus.RECEIVED_BY_BRANCH,
                    TerminalStatus.ACKNOWLEDGMENT_UPLOADED,
                    TerminalStatus.QR_CODE_DOWNLOADED
            );
        };

        Pageable pageable = PageRequest.of(Math.max(0, page), 15);
        Page<PosTerminalViewDto> terminals = posTerminalService.searchBranchReceiveTerminals(
                effectiveBranchId, filterStatuses, search, pageable);
        Map<String, Object> receiveStats = posTerminalService.getBranchReceiveStats(effectiveBranchId);

        Pageable rollPageable = PageRequest.of(Math.max(0, rollPage), 15);
        var rollPaperRequisitions = requisitionService.searchBranchReceiveRequisitions(
                effectiveBranchId, search, rollPageable);
        long rollPaperDispatchedCount = requisitionService.getDispatchedCount(effectiveBranchId);

        String activeTab = "roll-paper".equalsIgnoreCase(tab) ? "roll-paper" : "pos";

        model.addAttribute("terminals", terminals);
        model.addAttribute("receiveStats", receiveStats);
        model.addAttribute("rollPaperRequisitions", rollPaperRequisitions);
        model.addAttribute("rollPaperDispatchedCount", rollPaperDispatchedCount);
        model.addAttribute("activeTab", activeTab);
        model.addAttribute("stage", normalizedStage);
        model.addAttribute("search", search);
        model.addAttribute("isBranchUser", isBranchUser);
        model.addAttribute("userBranchName", userBranchName);
        model.addAttribute("activeMenu", "pos-branch-receive");

        return "posterminal/branch-receive";
    }

    @org.springframework.web.bind.annotation.PostMapping("/{id}/confirm-receipt")
    @PreAuthorize("hasAnyAuthority('POS_RECEIVE', 'TERMINAL_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String confirmReceipt(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            Principal principal,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
            @RequestParam(required = false) String returnUrl) {
        try {
            User user = resolveUser(principal);
            posTerminalService.verifyBranchAccess(id, user);
            posTerminalService.confirmReceipt(id, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "Physical POS machine receipt successfully confirmed at branch.");
        } catch (Exception e) {
            log.error("Error confirming POS receipt", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:" + resolveSafeReturnUrl(returnUrl, "/pos-terminals");
    }

    @org.springframework.web.bind.annotation.PostMapping("/{id}/upload-acknowledgment")
    @PreAuthorize("hasAnyAuthority('POS_ACK_UPLOAD', 'POS_RECEIVE', 'TERMINAL_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String uploadAcknowledgment(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @RequestParam("acknowledgmentFile") org.springframework.web.multipart.MultipartFile file,
            Principal principal,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
            @RequestParam(required = false) String returnUrl) {
        try {
            User user = resolveUser(principal);
            posTerminalService.verifyBranchAccess(id, user);
            posTerminalService.uploadAcknowledgment(id, file, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "Signed merchant acknowledgment slip uploaded successfully. Forwarded to Head Office for verification & activation.");
        } catch (Exception e) {
            log.error("Error uploading acknowledgment", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:" + resolveSafeReturnUrl(returnUrl, "/pos-terminals");
    }

    @org.springframework.web.bind.annotation.PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyAuthority('POS_ACTIVATE', 'TERMINAL_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String activateTerminal(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            Principal principal,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
            @RequestParam(required = false) String returnUrl) {
        try {
            posTerminalService.activateTerminal(id, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "POS Terminal successfully verified and activated. Status is now Delivered & Active.");
        } catch (Exception e) {
            log.error("Error activating terminal", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:" + resolveSafeReturnUrl(returnUrl, "/pos-terminals");
    }

    @GetMapping("/{id}/acknowledgment-document")
    @PreAuthorize("hasAnyAuthority('POS_TERMINAL_VIEW', 'POS_RECEIVE', 'POS_ACK_UPLOAD', 'POS_ACTIVATE', 'TERMINAL_MANAGE', 'APP_VIEW', 'QR_VIEW', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> downloadAcknowledgment(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            Principal principal) {
        try {
            User user = resolveUser(principal);
            posTerminalService.verifyBranchAccess(id, user);
            java.io.File file = posTerminalService.getAcknowledgmentFile(id);
            org.springframework.core.io.Resource resource = new org.springframework.core.io.FileSystemResource(file);
            String contentType = java.nio.file.Files.probeContentType(file.toPath());
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            return org.springframework.http.ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.parseMediaType(contentType))
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                    .body(resource);
        } catch (org.springframework.security.access.AccessDeniedException e) {
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
    }

    private User resolveUser(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByEmployeeId(principal.getName()).orElse(null);
    }

    private String resolveSafeReturnUrl(String returnUrl, String fallback) {
        if (returnUrl == null) {
            return fallback;
        }
        String trimmed = returnUrl.trim();
        if ((trimmed.startsWith("/pos-terminals") || trimmed.startsWith("/applications/"))
                && !trimmed.startsWith("//")) {
            return trimmed;
        }
        return fallback;
    }
}

