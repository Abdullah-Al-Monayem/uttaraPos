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
}

