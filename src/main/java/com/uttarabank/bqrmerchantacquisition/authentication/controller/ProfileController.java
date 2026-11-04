package com.uttarabank.bqrmerchantacquisition.authentication.controller;

import com.uttarabank.bqrmerchantacquisition.authentication.service.UserManagementService;
import com.uttarabank.bqrmerchantacquisition.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserManagementService userManagementService;
    private final DashboardService dashboardService;

    public ProfileController(UserManagementService userManagementService, DashboardService dashboardService) {
        this.userManagementService = userManagementService;
        this.dashboardService = dashboardService;
    }

    @PostMapping("/change-password")
    @ResponseBody
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword) {

        Map<String, String> response = new HashMap<>();

        if (!newPassword.equals(confirmPassword)) {
            response.put("error", "New password and confirm password do not match.");
            return ResponseEntity.badRequest().body(response);
        }

        com.uttarabank.bqrmerchantacquisition.util.PasswordPolicyValidator.ValidationResult valResult =
                com.uttarabank.bqrmerchantacquisition.util.PasswordPolicyValidator.validate(newPassword != null ? newPassword.trim() : null);
        if (!valResult.isValid()) {
            response.put("error", valResult.getErrorMessage());
            return ResponseEntity.badRequest().body(response);
        }

        try {
            String username = dashboardService.getCurrentUsername();
            userManagementService.changePassword(username, currentPassword, newPassword);
            response.put("success", "Password changed successfully.");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("error", "An unexpected error occurred.");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @org.springframework.web.bind.annotation.GetMapping("/keep-alive")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> keepAlive() {
        return ResponseEntity.ok(Map.of("status", "active", "timestamp", System.currentTimeMillis()));
    }
}
