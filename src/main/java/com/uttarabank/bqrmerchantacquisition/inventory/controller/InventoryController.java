package com.uttarabank.bqrmerchantacquisition.inventory.controller;

import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCardStatus;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineFormDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardFormDto;
import com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryBulkImportService;
import com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;
    private final InventoryBulkImportService inventoryBulkImportService;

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

    // =========================================================================
    // BULK UPLOAD: POS MACHINES & SIM CARDS (.xlsx / .xls / .csv)
    // =========================================================================

    @GetMapping("/machines/sample-template")
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadMachineSampleTemplate(@RequestParam(defaultValue = "xlsx") String format) {
        boolean isCsv = "csv".equalsIgnoreCase(format);
        byte[] fileBytes = inventoryBulkImportService.generateMachineSampleTemplate(format);
        String filename = isCsv ? "Sample_POS_Machine_Import.csv" : "Sample_POS_Machine_Import.xlsx";
        String contentType = isCsv
                ? "text/csv; charset=UTF-8"
                : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(fileBytes);
    }

    @PostMapping("/machines/bulk-preview")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<?> previewMachineBulkImport(@RequestParam("file") MultipartFile file) {
        try {
            PosMachineBulkPreviewResponseDto response = inventoryBulkImportService.previewMachineBulkImport(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.warn("POS machine bulk preview failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage() != null ? e.getMessage() : "Failed to validate POS machine upload file."
            ));
        }
    }

    @PostMapping("/machines/bulk-confirm")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<?> confirmMachineBulkImport(
            @RequestParam(value = "overwriteExisting", defaultValue = "false") boolean overwriteExisting,
            @RequestBody List<PosMachineBulkItemDto> items,
            Principal principal) {
        try {
            String username = principal != null ? principal.getName() : "SYSTEM";
            Map<String, Object> result = inventoryBulkImportService.confirmMachineBulkImport(items, overwriteExisting, username);
            int imported = (int) result.get("importedCount");
            int updated = (int) result.get("updatedCount");

            StringBuilder msg = new StringBuilder();
            if (imported > 0) msg.append(imported).append(" new POS machine(s) added to stock");
            if (updated > 0) {
                if (!msg.isEmpty()) msg.append(" and ");
                msg.append(updated).append(" existing POS machine(s) updated");
            }
            if (msg.isEmpty()) msg.append("No POS machines were imported or updated.");
            else msg.append(" successfully.");

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "importedCount", imported,
                    "updatedCount", updated,
                    "message", msg.toString()
            ));
        } catch (Exception e) {
            log.error("POS machine bulk import failed", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage() != null ? e.getMessage() : "Bulk import failed."
            ));
        }
    }

    @GetMapping("/sim-cards/sample-template")
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadSimSampleTemplate(@RequestParam(defaultValue = "xlsx") String format) {
        boolean isCsv = "csv".equalsIgnoreCase(format);
        byte[] fileBytes = inventoryBulkImportService.generateSimSampleTemplate(format);
        String filename = isCsv ? "Sample_SIM_Card_Import.csv" : "Sample_SIM_Card_Import.xlsx";
        String contentType = isCsv
                ? "text/csv; charset=UTF-8"
                : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(fileBytes);
    }

    @PostMapping("/sim-cards/bulk-preview")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<?> previewSimBulkImport(@RequestParam("file") MultipartFile file) {
        try {
            SimCardBulkPreviewResponseDto response = inventoryBulkImportService.previewSimBulkImport(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.warn("SIM card bulk preview failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage() != null ? e.getMessage() : "Failed to validate SIM card upload file."
            ));
        }
    }

    @PostMapping("/sim-cards/bulk-confirm")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('INVENTORY_MANAGE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<?> confirmSimBulkImport(
            @RequestParam(value = "overwriteExisting", defaultValue = "false") boolean overwriteExisting,
            @RequestBody List<SimCardBulkItemDto> items,
            Principal principal) {
        try {
            String username = principal != null ? principal.getName() : "SYSTEM";
            Map<String, Object> result = inventoryBulkImportService.confirmSimBulkImport(items, overwriteExisting, username);
            int imported = (int) result.get("importedCount");
            int updated = (int) result.get("updatedCount");

            StringBuilder msg = new StringBuilder();
            if (imported > 0) msg.append(imported).append(" new SIM card(s) added to stock");
            if (updated > 0) {
                if (!msg.isEmpty()) msg.append(" and ");
                msg.append(updated).append(" existing SIM card(s) updated");
            }
            if (msg.isEmpty()) msg.append("No SIM cards were imported or updated.");
            else msg.append(" successfully.");

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "importedCount", imported,
                    "updatedCount", updated,
                    "message", msg.toString()
            ));
        } catch (Exception e) {
            log.error("SIM card bulk import failed", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage() != null ? e.getMessage() : "Bulk import failed."
            ));
        }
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

