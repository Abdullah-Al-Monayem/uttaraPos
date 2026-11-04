package com.uttarabank.bqrmerchantacquisition.common.header;

import com.uttarabank.bqrmerchantacquisition.dashboard.service.DashboardService;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalHeaderAdvice {

    private final DashboardService dashboardService;
    private final SystemConfigurationService systemConfigurationService;

    public GlobalHeaderAdvice(DashboardService dashboardService,
                              SystemConfigurationService systemConfigurationService) {
        this.dashboardService = dashboardService;
        this.systemConfigurationService = systemConfigurationService;
    }

    @ModelAttribute("username")
    public String populateUsername() {
        return dashboardService.getCurrentUsername();
    }

    @ModelAttribute("role")
    public String populateRole() {
        return dashboardService.getCurrentUserRole();
    }

    @ModelAttribute("sessionTimeoutMinutes")
    public int populateSessionTimeoutMinutes() {
        try {
            String val = systemConfigurationService.getConfigValue("SECURITY_SESSION_TIMEOUT_MINUTES", "30");
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            return 30;
        }
    }
}

