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

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String index(
            @RequestParam(required = false) TerminalStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long branchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "terminals") String tab,
            Principal principal,
            Model model) {

        Long effectiveBranchId = null;
        boolean isBranchUser = false;
        String userBranchName = null;

        if (principal != null) {
            User user = userRepository.findByEmployeeId(principal.getName()).orElse(null);
            if (user != null && user.getRole() != null) {
                String roleName = user.getRole().getName();
                // Branch maker and checker are strictly locked to their own branch
                if (roleName.contains("BRANCH") && user.getBranch() != null) {
                    effectiveBranchId = (long) user.getBranch().getId();
                    isBranchUser = true;
                    userBranchName = user.getBranch().getBranchName();
                } else {
                    // Admin / POS Admin / Central user can filter by any branch or view all
                    effectiveBranchId = branchId;
                }
            }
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

    @org.springframework.web.bind.annotation.PostMapping("/{id}/confirm-receipt")
    @PreAuthorize("hasAuthority('APP_CREATE') or hasRole('BRANCH_MAKER') or hasRole('ADMIN')")
    public String confirmReceipt(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            Principal principal,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
            @RequestParam(required = false) String returnUrl) {
        try {
            posTerminalService.confirmReceipt(id, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "Physical POS machine receipt successfully confirmed at branch.");
        } catch (Exception e) {
            log.error("Error confirming POS receipt", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl.trim();
        }
        return "redirect:/pos-terminals";
    }

    @org.springframework.web.bind.annotation.PostMapping("/{id}/upload-acknowledgment")
    @PreAuthorize("hasAuthority('APP_CREATE') or hasRole('BRANCH_MAKER') or hasRole('ADMIN')")
    public String uploadAcknowledgment(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @RequestParam("acknowledgmentFile") org.springframework.web.multipart.MultipartFile file,
            Principal principal,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
            @RequestParam(required = false) String returnUrl) {
        try {
            posTerminalService.uploadAcknowledgment(id, file, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "Signed merchant acknowledgment slip uploaded successfully. Forwarded to Head Office for verification & activation.");
        } catch (Exception e) {
            log.error("Error uploading acknowledgment", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl.trim();
        }
        return "redirect:/pos-terminals";
    }

    @org.springframework.web.bind.annotation.PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'POS_ADMIN', 'CD_ADMIN')")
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
        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl.trim();
        }
        return "redirect:/pos-terminals";
    }

    @GetMapping("/{id}/acknowledgment-document")
    @PreAuthorize("isAuthenticated()")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> downloadAcknowledgment(
            @org.springframework.web.bind.annotation.PathVariable Long id) {
        try {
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
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
    }
}

