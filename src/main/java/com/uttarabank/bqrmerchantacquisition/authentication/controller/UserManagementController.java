package com.uttarabank.bqrmerchantacquisition.authentication.controller;

import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserFormDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.UserResponseDto;
import com.uttarabank.bqrmerchantacquisition.authentication.service.UserManagementService;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.zone.service.ZoneService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasAnyAuthority('USER_VIEW', 'USER_CREATE', 'USER_EDIT', 'USER_DELETE', 'USER_IMPORT', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
public class UserManagementController {

    private final UserManagementService userManagementService;
    private final ZoneService zoneService;

    public UserManagementController(UserManagementService userManagementService, ZoneService zoneService) {
        this.userManagementService = userManagementService;
        this.zoneService = zoneService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('USER_VIEW', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String listUsers(Model model) {
        List<UserResponseDto> users = userManagementService.getAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("roles", userManagementService.getAllRoles());
        model.addAttribute("branches", userManagementService.getAllBranches());
        model.addAttribute("zones", zoneService.getAllZones());
        model.addAttribute("userForm", new UserFormDto());
        model.addAttribute("activeMenu", "user-management");

        String currentUsername = "";
        Long currentUserId = null;
        boolean isCurrentActorSuperAdmin = false;
        try {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                currentUsername = auth.getName();
                User actor = userManagementService.getUserEntityByEmployeeId(currentUsername);
                if (actor != null) {
                    currentUserId = actor.getId();
                    isCurrentActorSuperAdmin = userManagementService.isSuperOrSystemAdmin(actor);
                }
            }
        } catch (Exception ignored) {}

        model.addAttribute("currentUsername", currentUsername);
        model.addAttribute("currentUserId", currentUserId);
        model.addAttribute("isCurrentActorSuperAdmin", isCurrentActorSuperAdmin);

        return "users/index";
    }

    @GetMapping("/{id}")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('USER_VIEW', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<UserResponseDto> getUserDetails(@PathVariable("id") Long id) {
        try {
            UserResponseDto user = userManagementService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('USER_CREATE', 'ADMIN', 'ROLE_ADMIN')")
    public String createUser(@ModelAttribute("userForm") UserFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            userManagementService.createUser(dto);
            redirectAttributes.addFlashAttribute("successMessage", "User '" + dto.getEmployeeId() + "' created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create user: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/update")
    @PreAuthorize("hasAnyAuthority('USER_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String updateUser(@ModelAttribute("userForm") UserFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            userManagementService.updateUser(dto.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "User updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update user: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyAuthority('USER_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String toggleStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean isEnabled = userManagementService.toggleUserStatus(id);
            String statusStr = isEnabled ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("successMessage", "User account successfully " + statusStr + "!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update user status: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasAnyAuthority('USER_UNLOCK', 'USER_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String unlockUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userManagementService.unlockUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User account successfully unlocked!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to unlock user: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyAuthority('USER_DELETE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userManagementService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User successfully deleted!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete user: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @GetMapping("/sample-template")
    @PreAuthorize("hasAnyAuthority('USER_IMPORT', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<byte[]> downloadSampleTemplate() {
        byte[] excelBytes = userManagementService.generateSampleTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Sample_User_Import.xlsx\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(excelBytes);
    }

    @PostMapping("/bulk-preview")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('USER_IMPORT', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<?> previewBulkImport(@RequestParam("file") MultipartFile file) {
        try {
            UserBulkPreviewResponseDto response = userManagementService.previewBulkImport(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/bulk-confirm")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('USER_IMPORT', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<?> confirmBulkImport(
            @RequestParam(value = "overwriteExisting", defaultValue = "false") boolean overwriteExisting,
            @RequestBody List<UserBulkItemDto> items) {
        try {
            Map<String, Object> result = userManagementService.confirmBulkImport(items, overwriteExisting);
            int imported = (int) result.get("importedCount");
            int updated = (int) result.get("updatedCount");

            StringBuilder msg = new StringBuilder();
            if (imported > 0) {
                msg.append(imported).append(" new user(s) imported successfully. ");
            }
            if (updated > 0) {
                msg.append(updated).append(" existing user(s) updated successfully.");
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "importedCount", imported,
                    "updatedCount", updated,
                    "message", msg.toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/bulk-status")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('USER_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<?> bulkStatusChange(@RequestParam("status") boolean status, @RequestBody List<Long> userIds) {
        try {
            int updated = userManagementService.bulkUpdateStatus(userIds, status);
            String statusStr = status ? "activated" : "deactivated";
            return ResponseEntity.ok(Map.of("success", true, "updatedCount", updated, "message", updated + " users " + statusStr + " successfully!"));
        } catch (Throwable t) {
            return ResponseEntity.ok(Map.of("success", false, "message", t.getMessage() != null ? t.getMessage() : "Bulk status update failed"));
        }
    }

    @PostMapping("/bulk-delete")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('USER_DELETE', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<?> bulkDelete(@RequestBody List<Long> userIds) {
        try {
            Map<String, Object> result = userManagementService.bulkDelete(userIds);
            int deleted = (int) result.get("deletedCount");
            int skipped = (int) result.get("skippedCount");
            String msg = deleted + " users deleted successfully.";
            if (skipped > 0) {
                msg += " (" + skipped + " users could not be deleted because they are primary admin or have linked applications).";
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
}

