package com.uttarabank.bqrmerchantacquisition.zone.controller;

import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchResponseDto;
import com.uttarabank.bqrmerchantacquisition.zone.dto.ZoneDto;
import com.uttarabank.bqrmerchantacquisition.zone.service.ZoneService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping({"/zones", "/zone"})
@PreAuthorize("hasAnyAuthority('ZONE_VIEW', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN')")
public class ZoneController {

    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @GetMapping
    public String listZones(Model model) {
        List<ZoneDto> zones = zoneService.getAllZones();
        model.addAttribute("zones", zones);
        model.addAttribute("zoneForm", new ZoneDto());
        model.addAttribute("activeMenu", "zone-management");
        return "zones/index";
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<ZoneDto> getZoneDetails(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(zoneService.getZoneById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/branches")
    @ResponseBody
    public ResponseEntity<List<BranchResponseDto>> getZoneBranches(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(zoneService.getBranchesForZone(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/api/active")
    @ResponseBody
    public ResponseEntity<List<ZoneDto>> getActiveZones() {
        return ResponseEntity.ok(zoneService.getActiveZones());
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('ZONE_CREATE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN')")
    public String createZone(@ModelAttribute("zoneForm") ZoneDto dto, RedirectAttributes redirectAttributes) {
        try {
            zoneService.createZone(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Zone '" + dto.getZoneName() + " [" + dto.getZoneCode() + "]' created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create zone: " + e.getMessage());
        }
        return "redirect:/zones";
    }

    @PostMapping("/update")
    @PreAuthorize("hasAnyAuthority('ZONE_EDIT', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN')")
    public String updateZone(@ModelAttribute("zoneForm") ZoneDto dto, RedirectAttributes redirectAttributes) {
        try {
            zoneService.updateZone(dto.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Zone updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update zone: " + e.getMessage());
        }
        return "redirect:/zones";
    }

    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyAuthority('ZONE_EDIT', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleStatusAjax(@PathVariable("id") Long id) {
        try {
            boolean isEnabled = zoneService.toggleZoneStatus(id);
            return ResponseEntity.ok(Map.of("success", true, "status", isEnabled, "message", "Zone status updated successfully!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyAuthority('ZONE_DELETE', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN')")
    public String deleteZone(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            zoneService.deleteZone(id);
            redirectAttributes.addFlashAttribute("successMessage", "Zone successfully deleted!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete zone: " + e.getMessage());
        }
        return "redirect:/zones";
    }
}
