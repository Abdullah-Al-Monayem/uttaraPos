package com.uttarabank.bqrmerchantacquisition.authentication.controller;

import com.uttarabank.bqrmerchantacquisition.authentication.dto.RoleFormDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.RoleResponseDto;
import com.uttarabank.bqrmerchantacquisition.authentication.service.RoleManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/roles")
@PreAuthorize("hasAnyAuthority('ROLE_VIEW', 'ROLE_CREATE', 'ROLE_EDIT', 'ROLE_DELETE', 'ADMIN', 'ROLE_ADMIN')")
public class RoleManagementController {

    private final RoleManagementService roleManagementService;

    public RoleManagementController(RoleManagementService roleManagementService) {
        this.roleManagementService = roleManagementService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_VIEW', 'ADMIN', 'ROLE_ADMIN')")
    public String listRoles(Model model) {
        List<RoleResponseDto> roles = roleManagementService.getAllRoles();
        model.addAttribute("roles", roles);
        model.addAttribute("groupedPermissions", roleManagementService.getAllGroupedPermissions());
        model.addAttribute("allPermissions", roleManagementService.getAllPermissions());
        model.addAttribute("roleForm", new RoleFormDto());
        model.addAttribute("activeMenu", "role-management");
        return "roles/index";
    }

    @GetMapping("/{id}")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('ROLE_VIEW', 'ADMIN', 'ROLE_ADMIN')")
    public ResponseEntity<RoleResponseDto> getRoleDetails(@PathVariable("id") Long id) {
        try {
            RoleResponseDto role = roleManagementService.getRoleById(id);
            return ResponseEntity.ok(role);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('ROLE_CREATE', 'ADMIN', 'ROLE_ADMIN')")
    public String createRole(@ModelAttribute("roleForm") RoleFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            roleManagementService.createRole(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Role '" + dto.getName() + "' created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create role: " + e.getMessage());
        }
        return "redirect:/roles";
    }

    @PostMapping("/update")
    @PreAuthorize("hasAnyAuthority('ROLE_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String updateRole(@ModelAttribute("roleForm") RoleFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            roleManagementService.updateRole(dto.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Role updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update role: " + e.getMessage());
        }
        return "redirect:/roles";
    }

    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyAuthority('ROLE_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String toggleStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean isEnabled = roleManagementService.toggleRoleStatus(id);
            String statusStr = isEnabled ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("successMessage", "Role status successfully " + statusStr + "!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update role status: " + e.getMessage());
        }
        return "redirect:/roles";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyAuthority('ROLE_DELETE', 'ADMIN', 'ROLE_ADMIN')")
    public String deleteRole(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            roleManagementService.deleteRole(id);
            redirectAttributes.addFlashAttribute("successMessage", "Role successfully deleted!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete role: " + e.getMessage());
        }
        return "redirect:/roles";
    }
}
