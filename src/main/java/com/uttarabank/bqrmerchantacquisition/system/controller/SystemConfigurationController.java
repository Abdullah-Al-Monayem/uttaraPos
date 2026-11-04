package com.uttarabank.bqrmerchantacquisition.system.controller;

import com.uttarabank.bqrmerchantacquisition.system.dto.SystemConfigurationDto;
import com.uttarabank.bqrmerchantacquisition.system.dto.SystemConfigurationFormDto;
import com.uttarabank.bqrmerchantacquisition.system.service.ApplicationLookupConfigService;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import com.uttarabank.bqrmerchantacquisition.domain.reference.MccCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/configurations")
@PreAuthorize("hasAnyAuthority('CONFIG_VIEW', 'CONFIG_EDIT', 'SECURITY_MANAGE', 'ADMIN', 'ROLE_ADMIN')")
public class SystemConfigurationController {

    private final SystemConfigurationService configService;
    private final ApplicationLookupConfigService lookupService;
    private final com.uttarabank.bqrmerchantacquisition.authentication.service.LoginAttemptService loginAttemptService;

    public SystemConfigurationController(SystemConfigurationService configService,
                                         ApplicationLookupConfigService lookupService,
                                         com.uttarabank.bqrmerchantacquisition.authentication.service.LoginAttemptService loginAttemptService) {
        this.configService = configService;
        this.lookupService = lookupService;
        this.loginAttemptService = loginAttemptService;
    }

    @GetMapping
    public String listConfigurations(Model model) {
        // Feature Toggles
        model.addAttribute("isOwnAccountEnabled", configService.isFeatureEnabled("FEATURE_OWN_ACCOUNT_PAYMENT_METHOD"));
        model.addAttribute("isIbftEnabled", configService.isFeatureEnabled("FEATURE_IBFT_PAYMENT_METHOD"));
        model.addAttribute("isRemoteBranchEnabled", configService.isFeatureEnabled("FEATURE_REMOTE_BRANCH"));
        model.addAttribute("isMaintenanceModeEnabled", configService.isFeatureEnabled("SYSTEM_MAINTENANCE_MODE"));

        // Security & Brute Force Controls
        model.addAttribute("isRateLimitEnabled", configService.isFeatureEnabled("SECURITY_RATE_LIMIT_ENABLED"));
        model.addAttribute("maxLoginAttempts", configService.getConfigValue("SECURITY_MAX_LOGIN_ATTEMPTS", "5"));
        model.addAttribute("lockoutDurationMinutes", configService.getConfigValue("SECURITY_LOCKOUT_DURATION_MINUTES", "5"));
        model.addAttribute("sessionTimeoutMinutes", configService.getConfigValue("SECURITY_SESSION_TIMEOUT_MINUTES", "30"));
        model.addAttribute("maxConcurrentSessions", configService.getConfigValue("SECURITY_MAX_CONCURRENT_SESSIONS", "2"));
        model.addAttribute("rateLimitMaxPerMin", configService.getConfigValue("SECURITY_RATE_LIMIT_MAX_PER_MINUTE", "10"));
        model.addAttribute("isProgressiveDelayEnabled", configService.isFeatureEnabled("SECURITY_PROGRESSIVE_DELAY_ENABLED"));
        model.addAttribute("blockedIps", loginAttemptService.getBlockedIps());

        // Dynamic Application Form Lookups
        model.addAttribute("businessTypes", lookupService.getAllBusinessTypes());
        model.addAttribute("merchantTypes", lookupService.getAllMerchantTypes());
        model.addAttribute("districts", lookupService.getAllDistricts());
        model.addAttribute("divisions", lookupService.getAllDivisions());
        model.addAttribute("mccCodes", lookupService.getAllMccCodes());
        // MDR Configuration Policy & Defaults
        model.addAttribute("isMdrEditable", configService.isFeatureEnabled("FEATURE_MDR_EDITABLE"));
        model.addAttribute("isOnUsAccountMdrEditable", configService.isFeatureEnabled("FEATURE_MDR_ON_US_ACCOUNT_EDITABLE"));
        model.addAttribute("isOnUsCreditMdrEditable", configService.isFeatureEnabled("FEATURE_MDR_ON_US_CREDIT_EDITABLE"));
        model.addAttribute("isOtherAccountMdrEditable", configService.isFeatureEnabled("FEATURE_MDR_OTHER_ACCOUNT_EDITABLE"));
        model.addAttribute("isOtherCreditMdrEditable", configService.isFeatureEnabled("FEATURE_MDR_OTHER_CREDIT_EDITABLE"));

        model.addAttribute("mdrDefaultOnUsAccount", configService.getConfigValue("MDR_DEFAULT_ON_US_ACCOUNT", "0.00"));
        model.addAttribute("mdrDefaultOnUsCredit", configService.getConfigValue("MDR_DEFAULT_ON_US_CREDIT", "0.00"));
        model.addAttribute("mdrDefaultOtherAccount", configService.getConfigValue("MDR_DEFAULT_OTHER_ACCOUNT", "0.00"));
        model.addAttribute("mdrDefaultOtherCredit", configService.getConfigValue("MDR_DEFAULT_OTHER_CREDIT", "0.00"));

        // File Upload Limits
        model.addAttribute("appFormMaxFileSizeValue", configService.getConfigValue("FILE_MAX_SIZE_APPLICATION_FORM_VALUE", "1"));
        model.addAttribute("appFormMaxFileSizeUnit", configService.getConfigValue("FILE_MAX_SIZE_APPLICATION_FORM_UNIT", "MB"));
        model.addAttribute("appFormMaxFileSizeBytes", configService.getAppFormMaxFileSizeBytes());
        model.addAttribute("appFormMaxFileSizeFormatted", configService.getAppFormMaxFileSizeFormatted());

        model.addAttribute("qrMaxFileSizeValue", configService.getConfigValue("FILE_MAX_SIZE_QR_CODE_VALUE", "1"));
        model.addAttribute("qrMaxFileSizeUnit", configService.getConfigValue("FILE_MAX_SIZE_QR_CODE_UNIT", "MB"));
        model.addAttribute("qrMaxFileSizeBytes", configService.getQrMaxFileSizeBytes());
        model.addAttribute("qrMaxFileSizeFormatted", configService.getQrMaxFileSizeFormatted());

        model.addAttribute("activeMenu", "system-configuration");
        return "configurations/index";
    }

    @PostMapping("/toggle-by-key")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleByKey(
            @RequestParam("configKey") String configKey,
            @RequestParam(value = "enabled", required = false) Boolean enabled,
            @AuthenticationPrincipal UserDetails userDetails) {
        Map<String, Object> response = new HashMap<>();
        try {
            String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
            SystemConfigurationDto updated = configService.setFeatureStatus(configKey, enabled, username);

            boolean ownAccountState = configService.isFeatureEnabled("FEATURE_OWN_ACCOUNT_PAYMENT_METHOD");
            boolean ibftState = configService.isFeatureEnabled("FEATURE_IBFT_PAYMENT_METHOD");
            boolean remoteBranchState = configService.isFeatureEnabled("FEATURE_REMOTE_BRANCH");
            boolean mdrEditableState = configService.isFeatureEnabled("FEATURE_MDR_EDITABLE");
            boolean onUsAccEditable = configService.isFeatureEnabled("FEATURE_MDR_ON_US_ACCOUNT_EDITABLE");
            boolean onUsCreditEditable = configService.isFeatureEnabled("FEATURE_MDR_ON_US_CREDIT_EDITABLE");
            boolean otherAccEditable = configService.isFeatureEnabled("FEATURE_MDR_OTHER_ACCOUNT_EDITABLE");
            boolean otherCreditEditable = configService.isFeatureEnabled("FEATURE_MDR_OTHER_CREDIT_EDITABLE");

            response.put("success", true);
            response.put("configKey", updated.getConfigKey());
            response.put("enabled", updated.isEnabled());
            response.put("isOwnAccountEnabled", ownAccountState);
            response.put("isIbftEnabled", ibftState);
            response.put("isRemoteBranchEnabled", remoteBranchState);
            response.put("isMdrEditable", mdrEditableState);
            response.put("isOnUsAccountMdrEditable", onUsAccEditable);
            response.put("isOnUsCreditMdrEditable", onUsCreditEditable);
            response.put("isOtherAccountMdrEditable", otherAccEditable);
            response.put("isOtherCreditMdrEditable", otherCreditEditable);

            String message;
            if ("FEATURE_IBFT_PAYMENT_METHOD".equals(configKey) && updated.isEnabled()) {
                message = "IBFT enabled! Remote Branch has also been enabled automatically.";
            } else if ("FEATURE_REMOTE_BRANCH".equals(configKey) && !updated.isEnabled() && !ibftState) {
                message = "Remote Branch disabled. (IBFT has also been disabled).";
            } else {
                message = updated.getDisplayName() + " is now " + (updated.isEnabled() ? "ENABLED" : "DISABLED") + ".";
            }

            response.put("message", message);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<SystemConfigurationDto> getConfigurationDetails(@PathVariable("id") Long id) {
        try {
            SystemConfigurationDto config = configService.getConfigurationById(id);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String createConfiguration(
            @ModelAttribute("configForm") SystemConfigurationFormDto formDto,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
            SystemConfigurationDto created = configService.createConfiguration(formDto, username);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Feature / Configuration '" + created.getDisplayName() + " [" + created.getConfigKey() + "]' created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create configuration: " + e.getMessage());
        }
        return "redirect:/configurations";
    }

    @PostMapping("/update")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String updateConfiguration(
            @ModelAttribute("configForm") SystemConfigurationFormDto formDto,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
            configService.updateConfiguration(formDto.getId(), formDto, username);
            redirectAttributes.addFlashAttribute("successMessage", "Configuration updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update configuration: " + e.getMessage());
        }
        return "redirect:/configurations";
    }

    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleStatus(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Map<String, Object> response = new HashMap<>();
        try {
            String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
            SystemConfigurationDto updated = configService.toggleStatus(id, username);

            response.put("success", true);
            response.put("id", updated.getId());
            response.put("configKey", updated.getConfigKey());
            response.put("enabled", updated.isEnabled());
            response.put("message", "Feature '" + updated.getDisplayName() + "' is now " + (updated.isEnabled() ? "ENABLED" : "DISABLED") + ".");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String deleteConfiguration(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
            configService.deleteConfiguration(id, username);
            redirectAttributes.addFlashAttribute("successMessage", "Configuration deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete configuration: " + e.getMessage());
        }
        return "redirect:/configurations";
    }

    // =========================================================================
    // Dynamic Application Form Fields - Business Types
    // =========================================================================

    @PostMapping("/business-types/save")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String saveBusinessType(@RequestParam(value = "id", required = false) Long id,
                                   @RequestParam("description") String description,
                                   RedirectAttributes redirectAttributes) {
        try {
            lookupService.saveBusinessType(id, description);
            redirectAttributes.addFlashAttribute("successMessage",
                    (id != null ? "Updated" : "Added") + " Business Type '" + description.trim() + "' successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to save Business Type: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    @PostMapping("/business-types/{id}/delete")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String deleteBusinessType(@PathVariable("id") Long id,
                                     RedirectAttributes redirectAttributes) {
        try {
            lookupService.deleteBusinessType(id);
            redirectAttributes.addFlashAttribute("successMessage", "Business Type deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete Business Type: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    // =========================================================================
    // Dynamic Application Form Fields - Merchant Types
    // =========================================================================

    @PostMapping("/merchant-types/save")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String saveMerchantType(@RequestParam(value = "id", required = false) Long id,
                                   @RequestParam("merchantType") String merchantType,
                                   RedirectAttributes redirectAttributes) {
        try {
            lookupService.saveMerchantType(id, merchantType);
            redirectAttributes.addFlashAttribute("successMessage",
                    (id != null ? "Updated" : "Added") + " Merchant Type '" + merchantType.trim() + "' successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to save Merchant Type: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    @PostMapping("/merchant-types/{id}/delete")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String deleteMerchantType(@PathVariable("id") Long id,
                                     RedirectAttributes redirectAttributes) {
        try {
            lookupService.deleteMerchantType(id);
            redirectAttributes.addFlashAttribute("successMessage", "Merchant Type deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete Merchant Type: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    // =========================================================================
    // Dynamic Application Form Fields - Districts
    // =========================================================================

    @PostMapping("/districts/save")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String saveDistrict(@RequestParam(value = "id", required = false) Long id,
                               @RequestParam("districtName") String districtName,
                               @RequestParam("districtCode") String districtCode,
                               @RequestParam("divisionId") Long divisionId,
                               RedirectAttributes redirectAttributes) {
        try {
            lookupService.saveDistrict(id, districtName, districtCode, divisionId);
            redirectAttributes.addFlashAttribute("successMessage",
                    (id != null ? "Updated" : "Added") + " District '" + districtName.trim().toUpperCase() + "' successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to save District: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    @PostMapping("/districts/{id}/delete")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String deleteDistrict(@PathVariable("id") Long id,
                                 RedirectAttributes redirectAttributes) {
        try {
            lookupService.deleteDistrict(id);
            redirectAttributes.addFlashAttribute("successMessage", "District deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete District: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    // =========================================================================
    // Dynamic Application Form Fields - MCC Codes
    // =========================================================================

    @PostMapping("/mcc-codes/save")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String saveMccCode(@RequestParam(value = "id", required = false) Long id,
                              @RequestParam("code") String code,
                              @RequestParam("categoryName") String categoryName,
                              @RequestParam(value = "status", defaultValue = "true") boolean status,
                              RedirectAttributes redirectAttributes) {
        try {
            lookupService.saveMccCode(id, code, categoryName, status);
            redirectAttributes.addFlashAttribute("successMessage",
                    (id != null ? "Updated" : "Added") + " MCC '" + code.trim() + " - " + categoryName.trim() + "' successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to save MCC Code: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    @PostMapping("/mcc-codes/{id}/delete")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String deleteMccCode(@PathVariable("id") Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            lookupService.deleteMccCode(id);
            redirectAttributes.addFlashAttribute("successMessage", "MCC Code deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete MCC Code: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    @PostMapping("/mcc-codes/{id}/toggle")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleMccStatus(@PathVariable("id") Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            MccCode updated = lookupService.toggleMccCodeStatus(id);
            response.put("success", true);
            response.put("id", updated.getId());
            response.put("code", updated.getCode());
            response.put("status", updated.isStatus());
            response.put("message", "MCC " + updated.getCode() + " is now " + (updated.isStatus() ? "Active" : "Inactive") + ".");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/security/unblock-ip")
    @PreAuthorize("hasAnyAuthority('SECURITY_MANAGE', 'CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String unblockIp(@RequestParam("ipAddress") String ipAddress,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            String actor = userDetails != null ? userDetails.getUsername() : "ADMIN";
            loginAttemptService.unblockIp(ipAddress, actor);
            redirectAttributes.addFlashAttribute("successMessage", "Client IP '" + ipAddress + "' was successfully unblocked!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to unblock IP: " + e.getMessage());
        }
        return "redirect:/configurations#pane-security-policy";
    }

    @PostMapping("/security/unblock-all-ips")
    @PreAuthorize("hasAnyAuthority('SECURITY_MANAGE', 'CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String unblockAllIps(@AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        try {
            String actor = userDetails != null ? userDetails.getUsername() : "ADMIN";
            loginAttemptService.unblockAllIps(actor);
            redirectAttributes.addFlashAttribute("successMessage", "All blocked client IP addresses were successfully cleared!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to clear blocked IPs: " + e.getMessage());
        }
        return "redirect:/configurations#pane-security-policy";
    }

    @PostMapping("/security/update-policy")
    @PreAuthorize("hasAnyAuthority('SECURITY_MANAGE', 'CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String updateSecurityPolicy(@RequestParam("maxLoginAttempts") String maxLoginAttempts,
                                       @RequestParam("lockoutDurationMinutes") String lockoutDurationMinutes,
                                       @RequestParam(value = "sessionTimeoutMinutes", defaultValue = "30") String sessionTimeoutMinutes,
                                       @RequestParam(value = "maxConcurrentSessions", defaultValue = "2") String maxConcurrentSessions,
                                       @RequestParam("rateLimitMaxPerMin") String rateLimitMaxPerMin,
                                       @RequestParam(value = "rateLimitEnabled", required = false) Boolean rateLimitEnabled,
                                       @RequestParam(value = "progressiveDelayEnabled", required = false) Boolean progressiveDelayEnabled,
                                       @AuthenticationPrincipal UserDetails userDetails,
                                       RedirectAttributes redirectAttributes) {
        try {
            String actor = userDetails != null ? userDetails.getUsername() : "ADMIN";
            configService.setConfigValue("SECURITY_MAX_LOGIN_ATTEMPTS", maxLoginAttempts, actor);
            configService.setConfigValue("SECURITY_LOCKOUT_DURATION_MINUTES", lockoutDurationMinutes, actor);
            configService.setConfigValue("SECURITY_SESSION_TIMEOUT_MINUTES", sessionTimeoutMinutes, actor);
            configService.setConfigValue("SECURITY_MAX_CONCURRENT_SESSIONS", maxConcurrentSessions, actor);
            configService.setConfigValue("SECURITY_RATE_LIMIT_MAX_PER_MINUTE", rateLimitMaxPerMin, actor);
            configService.setFeatureStatus("SECURITY_RATE_LIMIT_ENABLED", Boolean.TRUE.equals(rateLimitEnabled), actor);
            configService.setFeatureStatus("SECURITY_PROGRESSIVE_DELAY_ENABLED", Boolean.TRUE.equals(progressiveDelayEnabled), actor);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update security policy: " + e.getMessage());
        }
        return "redirect:/configurations#pane-security-policy";
    }

    @PostMapping("/mdr/update")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String updateMdrConfiguration(@RequestParam(value = "onUsMdrAccount", defaultValue = "0.00") String onUsMdrAccount,
                                         @RequestParam(value = "onUsMdrCredit", defaultValue = "0.00") String onUsMdrCredit,
                                         @RequestParam(value = "otherMdrAccount", defaultValue = "0.00") String otherMdrAccount,
                                         @RequestParam(value = "otherMdrCredit", defaultValue = "0.00") String otherMdrCredit,
                                         @RequestParam(value = "isOnUsAccountMdrEditable", required = false) Boolean isOnUsAccountMdrEditable,
                                         @RequestParam(value = "isOnUsCreditMdrEditable", required = false) Boolean isOnUsCreditMdrEditable,
                                         @RequestParam(value = "isOtherAccountMdrEditable", required = false) Boolean isOtherAccountMdrEditable,
                                         @RequestParam(value = "isOtherCreditMdrEditable", required = false) Boolean isOtherCreditMdrEditable,
                                         @AuthenticationPrincipal UserDetails userDetails,
                                         RedirectAttributes redirectAttributes) {
        try {
            String actor = userDetails != null ? userDetails.getUsername() : "ADMIN";
            configService.setConfigValue("MDR_DEFAULT_ON_US_ACCOUNT", onUsMdrAccount != null ? onUsMdrAccount.trim() : "0.00", actor);
            configService.setConfigValue("MDR_DEFAULT_ON_US_CREDIT", onUsMdrCredit != null ? onUsMdrCredit.trim() : "0.00", actor);
            configService.setConfigValue("MDR_DEFAULT_OTHER_ACCOUNT", otherMdrAccount != null ? otherMdrAccount.trim() : "0.00", actor);
            configService.setConfigValue("MDR_DEFAULT_OTHER_CREDIT", otherMdrCredit != null ? otherMdrCredit.trim() : "0.00", actor);

            configService.setFeatureStatus("FEATURE_MDR_ON_US_ACCOUNT_EDITABLE", Boolean.TRUE.equals(isOnUsAccountMdrEditable), actor);
            configService.setFeatureStatus("FEATURE_MDR_ON_US_CREDIT_EDITABLE", Boolean.TRUE.equals(isOnUsCreditMdrEditable), actor);
            configService.setFeatureStatus("FEATURE_MDR_OTHER_ACCOUNT_EDITABLE", Boolean.TRUE.equals(isOtherAccountMdrEditable), actor);
            configService.setFeatureStatus("FEATURE_MDR_OTHER_CREDIT_EDITABLE", Boolean.TRUE.equals(isOtherCreditMdrEditable), actor);

            redirectAttributes.addFlashAttribute("successMessage", "MDR policy and default rates updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update MDR configuration: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }

    @PostMapping("/file-sizes/update")
    @PreAuthorize("hasAnyAuthority('CONFIG_EDIT', 'ADMIN', 'ROLE_ADMIN')")
    public String updateFileSizeSettings(@RequestParam(value = "appFormSize", defaultValue = "1") Long appFormSize,
                                         @RequestParam(value = "appFormUnit", defaultValue = "MB") String appFormUnit,
                                         @RequestParam(value = "qrSize", defaultValue = "1") Long qrSize,
                                         @RequestParam(value = "qrUnit", defaultValue = "MB") String qrUnit,
                                         @AuthenticationPrincipal UserDetails userDetails,
                                         RedirectAttributes redirectAttributes) {
        try {
            String actor = userDetails != null ? userDetails.getUsername() : "ADMIN";
            if (appFormSize == null || appFormSize <= 0) {
                throw new IllegalArgumentException("Application form file size must be greater than 0.");
            }
            if (qrSize == null || qrSize <= 0) {
                throw new IllegalArgumentException("QR code file size must be greater than 0.");
            }
            appFormUnit = "KB".equalsIgnoreCase(appFormUnit) ? "KB" : "MB";
            qrUnit = "KB".equalsIgnoreCase(qrUnit) ? "KB" : "MB";

            configService.setConfigValue("FILE_MAX_SIZE_APPLICATION_FORM_VALUE", String.valueOf(appFormSize), actor);
            configService.setConfigValue("FILE_MAX_SIZE_APPLICATION_FORM_UNIT", appFormUnit, actor);
            configService.setConfigValue("FILE_MAX_SIZE_QR_CODE_VALUE", String.valueOf(qrSize), actor);
            configService.setConfigValue("FILE_MAX_SIZE_QR_CODE_UNIT", qrUnit, actor);

            redirectAttributes.addFlashAttribute("successMessage",
                    "File upload size limits updated successfully! (Application Form: " + appFormSize + " " + appFormUnit + ", QR Code: " + qrSize + " " + qrUnit + ")");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update file size limits: " + e.getMessage());
        }
        return "redirect:/configurations#pane-application-form";
    }
}
