package com.uttarabank.bqrmerchantacquisition.authentication.security;

import com.uttarabank.bqrmerchantacquisition.authentication.service.LoginAttemptService;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final SystemConfigurationService systemConfigurationService;
    private final LoginAttemptService loginAttemptService;

    public CustomAuthenticationSuccessHandler(@org.springframework.context.annotation.Lazy SystemConfigurationService systemConfigurationService,
                                              @org.springframework.context.annotation.Lazy LoginAttemptService loginAttemptService) {
        this.systemConfigurationService = systemConfigurationService;
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String clientIp = resolveClientIp(request);
        String username = authentication != null ? authentication.getName() : null;
        loginAttemptService.processSuccessfulLogin(username, clientIp);

        // Check if Maintenance Mode is active
        boolean isMaintenanceActive = false;
        try {
            isMaintenanceActive = systemConfigurationService.isFeatureEnabled("SYSTEM_MAINTENANCE_MODE");
        } catch (Exception ignored) {}

        if (isMaintenanceActive) {
            boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(a -> a.equalsIgnoreCase("ADMIN") || a.equalsIgnoreCase("ROLE_ADMIN"));

            if (!isAdmin) {
                response.sendRedirect(request.getContextPath() + "/maintenance");
                return;
            }
        }

        // Dynamically configure session inactive timeout from system configuration
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        if (session != null) {
            int timeoutMinutes = 30;
            try {
                String val = systemConfigurationService.getConfigValue("SECURITY_SESSION_TIMEOUT_MINUTES", "30");
                timeoutMinutes = Integer.parseInt(val.trim());
            } catch (Exception ignored) {}
            session.setMaxInactiveInterval(Math.max(60, timeoutMinutes * 60));
        }

        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            if (userDetails.isPasswordChangeRequired()) {
                response.sendRedirect(request.getContextPath() + "/force-change-password");
                return;
            }
        }
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private String resolveClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp.trim();
        }
        return request.getRemoteAddr();
    }
}

