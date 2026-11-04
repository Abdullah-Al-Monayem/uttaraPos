package com.uttarabank.bqrmerchantacquisition.system.controller;

import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import com.uttarabank.bqrmerchantacquisition.util.SecurityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MaintenanceController {

    private final SystemConfigurationService systemConfigurationService;

    public MaintenanceController(SystemConfigurationService systemConfigurationService) {
        this.systemConfigurationService = systemConfigurationService;
    }

    @GetMapping("/maintenance")
    public String showMaintenancePage(Model model) {
        boolean isMaintenanceActive = true;
        try {
            isMaintenanceActive = systemConfigurationService.isFeatureEnabled("SYSTEM_MAINTENANCE_MODE");
        } catch (Exception ignored) {}

        boolean isAdmin = SecurityUtils.hasAuthority("ADMIN") || SecurityUtils.hasAuthority("ROLE_ADMIN");
        String username = SecurityUtils.getCurrentUsername();
        boolean isAuthenticated = !"SYSTEM".equals(username) && !"anonymousUser".equals(username);

        model.addAttribute("isMaintenanceActive", isMaintenanceActive);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("username", username);
        model.addAttribute("isAuthenticated", isAuthenticated);

        return "system/maintenance";
    }
}
