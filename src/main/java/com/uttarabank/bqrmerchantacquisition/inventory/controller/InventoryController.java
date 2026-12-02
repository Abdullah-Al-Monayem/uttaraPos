package com.uttarabank.bqrmerchantacquisition.inventory.controller;

import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCardStatus;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineFormDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardFormDto;
import com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('INVENTORY_VIEW', 'INVENTORY_MANAGE', 'TERMINAL_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String index(
            @RequestParam(required = false) String tab,
            @RequestParam(required = false) PosMachineStatus machineStatus,
            @RequestParam(required = false) String machineSearch,
            @RequestParam(defaultValue = "0") int machinePage,
            @RequestParam(required = false) SimCardStatus simStatus,
            @RequestParam(required = false) String simOperator,
            @RequestParam(required = false) String simSearch,
            @RequestParam(defaultValue = "0") int simPage,
            Model model) {

        String cleanMachineSearch = (machineSearch != null && !machineSearch.trim().isEmpty()) ? machineSearch.trim() : null;
        String cleanSimSearch = (simSearch != null && !simSearch.trim().isEmpty()) ? simSearch.trim() : null;
        String cleanSimOperator = (simOperator != null && !simOperator.trim().isEmpty()) ? simOperator.trim() : null;

        model.addAttribute("machines", inventoryService.getMachines(
                machineStatus, cleanMachineSearch, PageRequest.of(machinePage, 10, Sort.by("id").descending())));
        model.addAttribute("simCards", inventoryService.getSimCards(
                simStatus, cleanSimOperator, cleanSimSearch, PageRequest.of(simPage, 10, Sort.by("id").descending())));

        model.addAttribute("machineStatus", machineStatus);
        model.addAttribute("machineSearch", cleanMachineSearch);
        model.addAttribute("machinePage", machinePage);
        model.addAttribute("simStatus", simStatus);
        model.addAttribute("simOperator", cleanSimOperator);
        model.addAttribute("simSearch", cleanSimSearch);
        model.addAttribute("simPage", simPage);

        model.addAttribute("totalMachines", inventoryService.getTotalMachines());
        model.addAttribute("availableMachines", inventoryService.getAvailableMachinesCount());
        model.addAttribute("allocatedMachines", inventoryService.getAllocatedMachinesCount());
        model.addAttribute("totalSimCards", inventoryService.getTotalSimCards());
        model.addAttribute("availableSimCards", inventoryService.getAvailableSimCardsCount());

        model.addAttribute("machineStatuses", PosMachineStatus.values());
        model.addAttribute("simStatuses", SimCardStatus.values());
        model.addAttribute("availableMachinesList", inventoryService.getAvailableMachines());
        model.addAttribute("availableSimCardsList", inventoryService.getAvailableSimCards());
        model.addAttribute("activeMenu", "inventory");

        String resolvedTab = "machines";
        if ("sims".equalsIgnoreCase(tab) || simStatus != null || cleanSimOperator != null || cleanSimSearch != null || simPage > 0) {
            resolvedTab = "sims";
        }
        model.addAttribute("activeTab", resolvedTab);

        if (!model.containsAttribute("machineForm")) {
            model.addAttribute("machineForm", new PosMachineFormDto());
        }
        if (!model.containsAttribute("simForm")) {
            model.addAttribute("simForm", new SimCardFormDto());
        }

        return "inventory/index";
    }

    @PostMapping("/machines")
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String addMachine(
            @Valid @ModelAttribute("machineForm") PosMachineFormDto formDto,
            BindingResult bindingResult,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.machineForm", bindingResult);
            redirectAttributes.addFlashAttribute("machineForm", formDto);
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed for adding POS Machine.");
            return "redirect:/inventory";
        }

        try {
            inventoryService.createPosMachine(formDto, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "POS Machine " + formDto.getSerialNumber() + " added to stock successfully.");
        } catch (Exception e) {
            log.error("Failed to add POS machine", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("machineForm", formDto);
        }

        return "redirect:/inventory";
    }

    @PostMapping("/sim-cards")
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String addSimCard(
            @Valid @ModelAttribute("simForm") SimCardFormDto formDto,
            BindingResult bindingResult,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.simForm", bindingResult);
            redirectAttributes.addFlashAttribute("simForm", formDto);
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed for adding SIM Card.");
            return "redirect:/inventory";
        }

        try {
            inventoryService.createSimCard(formDto, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "SIM Card " + formDto.getMobileNumber() + " added to stock successfully.");
        } catch (Exception e) {
            log.error("Failed to add SIM card", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("simForm", formDto);
        }

        return "redirect:/inventory?tab=sims";
    }

    @PostMapping("/machines/{id}/bind-sim")
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String bindSim(
            @PathVariable Long id,
            @RequestParam Long simCardId,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            inventoryService.bindSimToMachine(id, simCardId, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "SIM card bound to POS machine successfully.");
        } catch (Exception e) {
            log.error("Failed to bind SIM to POS machine", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/inventory";
    }

    @PostMapping("/machines/{id}/unbind-sim")
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String unbindSim(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            inventoryService.unbindSimFromMachine(id, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "SIM card unbound from POS machine successfully.");
        } catch (Exception e) {
            log.error("Failed to unbind SIM from POS machine", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/inventory";
    }

    @PostMapping("/assign-terminal")
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'TERMINAL_MANAGE', 'POS_ACTIVATE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String assignToTerminal(
            @RequestParam Long terminalId,
            @RequestParam Long posMachineId,
            @RequestParam(required = false) Long simCardId,
            @RequestParam(required = false) String returnUrl,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            if (simCardId != null) {
                inventoryService.allocateHardwareToTerminal(terminalId, posMachineId, simCardId, principal != null ? principal.getName() : "SYSTEM");
            } else {
                inventoryService.assignPosToTerminal(terminalId, posMachineId, principal != null ? principal.getName() : "SYSTEM");
            }
            redirectAttributes.addFlashAttribute("successMessage",
                    "POS hardware assigned and dispatched to branch successfully.");
        } catch (Exception e) {
            log.error("Failed to assign POS hardware to terminal", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:" + resolveSafeReturnUrl(returnUrl, "/pos-terminals");
    }

    private String resolveSafeReturnUrl(String returnUrl, String fallback) {
        if (returnUrl == null) {
            return fallback;
        }
        String trimmed = returnUrl.trim();
        if ((trimmed.startsWith("/pos-terminals") || trimmed.startsWith("/applications/") || trimmed.startsWith("/inventory"))
                && !trimmed.startsWith("//")) {
            return trimmed;
        }
        return fallback;
    }
}

