package com.uttarabank.bqrmerchantacquisition.branch.controller;

import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchFormDto;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchResponseDto;
import com.uttarabank.bqrmerchantacquisition.branch.service.BranchManagementService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/branches")
@PreAuthorize("hasAnyAuthority('BRANCH_VIEW', 'BRANCH_CREATE', 'BRANCH_EDIT', 'BRANCH_DELETE', 'BRANCH_IMPORT', 'ADMIN', 'ROLE_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
public class BranchManagementController {

    private final BranchManagementService branchManagementService;
    private final com.uttarabank.bqrmerchantacquisition.zone.service.ZoneService zoneService;

    public BranchManagementController(BranchManagementService branchManagementService,
                                      com.uttarabank.bqrmerchantacquisition.zone.service.ZoneService zoneService) {
        this.branchManagementService = branchManagementService;
        this.zoneService = zoneService;
    }

    @GetMapping
    public String listBranches(Model model) {
        List<BranchResponseDto> branches = branchManagementService.getAllBranches();
        model.addAttribute("branches", branches);
        model.addAttribute("zones", zoneService.getAllZones());
        model.addAttribute("branchForm", new BranchFormDto());
        model.addAttribute("activeMenu", "branch-management");
        return "branches/index";
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<BranchResponseDto> getBranchDetails(@PathVariable("id") Long id) {
        try {
            BranchResponseDto branch = branchManagementService.getBranchById(id);
            return ResponseEntity.ok(branch);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/assigned-users")
    @ResponseBody
    public ResponseEntity<List<com.uttarabank.bqrmerchantacquisition.branch.dto.BranchAssignedUserDto>> getAssignedUsers(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(branchManagementService.getAssignedUsers(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/create")
    public String createBranch(@ModelAttribute("branchForm") BranchFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            branchManagementService.createBranch(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Branch '" + dto.getBranchName() + " [" + dto.getBranchCode() + "]' created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create branch: " + e.getMessage());
        }
        return "redirect:/branches";
    }

    @PostMapping("/update")
    public String updateBranch(@ModelAttribute("branchForm") BranchFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            branchManagementService.updateBranch(dto.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Branch updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update branch: " + e.getMessage());
        }
        return "redirect:/branches";
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean isEnabled = branchManagementService.toggleBranchStatus(id);
            String statusStr = isEnabled ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("successMessage", "Branch status successfully " + statusStr + "!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update branch status: " + e.getMessage());
        }
        return "redirect:/branches";
    }

    @GetMapping("/sample-template")
    public ResponseEntity<byte[]> downloadSampleTemplate() {
        byte[] excelBytes = branchManagementService.generateSampleTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Sample_Branch_Import.xlsx\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(excelBytes);
    }

    @PostMapping("/bulk-preview")
    @ResponseBody
    public ResponseEntity<?> previewBulkImport(@RequestParam("file") MultipartFile file) {
        try {
            BranchBulkPreviewResponseDto response = branchManagementService.previewBulkImport(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/bulk-confirm")
    @ResponseBody
    public ResponseEntity<?> confirmBulkImport(
            @RequestParam(value = "overwriteExisting", defaultValue = "false") boolean overwriteExisting,
            @RequestBody List<BranchBulkItemDto> items) {
        try {
            Map<String, Object> result = branchManagementService.confirmBulkImport(items, overwriteExisting);
            int imported = (int) result.get("importedCount");
            int updated = (int) result.get("updatedCount");

            StringBuilder msg = new StringBuilder();
            if (imported > 0) msg.append(imported).append(" new branches created");
            if (updated > 0) {
                if (!msg.isEmpty()) msg.append(" and ");
                msg.append(updated).append(" existing branches updated");
            }
            if (msg.isEmpty()) msg.append("No changes were made.");
            else msg.append(" successfully!");

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "importedCount", imported,
                    "updatedCount", updated,
                    "message", msg.toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/bulk-status")
    @ResponseBody
    public ResponseEntity<?> bulkStatusChange(@RequestParam("status") boolean status, @RequestBody List<Long> branchIds) {
        try {
            int updated = branchManagementService.bulkUpdateStatus(branchIds, status);
            String statusStr = status ? "activated" : "deactivated";
            return ResponseEntity.ok(Map.of("success", true, "updatedCount", updated, "message", updated + " branches " + statusStr + " successfully!"));
        } catch (Throwable t) {
            return ResponseEntity.ok(Map.of("success", false, "message", t.getMessage() != null ? t.getMessage() : "Bulk status update failed"));
        }
    }

    @PostMapping("/bulk-delete")
    @ResponseBody
    public ResponseEntity<?> bulkDelete(@RequestBody List<Long> branchIds) {
        try {
            Map<String, Object> result = branchManagementService.bulkDelete(branchIds);
            int deleted = (int) result.get("deletedCount");
            int skipped = (int) result.get("skippedCount");
            String msg = deleted + " branches deleted successfully.";
            if (skipped > 0) {
                msg += " (" + skipped + " branches could not be deleted because they have assigned users or active applications).";
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "deletedCount", deleted,
                    "skippedCount", skipped,
                    "skippedNames", result.get("skippedNames"),
                    "message", msg
            ));
        } catch (Throwable t) {
            return ResponseEntity.ok(Map.of("success", false, "message", t.getMessage() != null ? t.getMessage() : "Bulk delete failed"));
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteBranch(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            branchManagementService.deleteBranch(id);
            redirectAttributes.addFlashAttribute("successMessage", "Branch successfully deleted!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete branch: " + e.getMessage());
        }
        return "redirect:/branches";
    }
}
