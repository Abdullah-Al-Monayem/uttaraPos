package com.uttarabank.bqrmerchantacquisition.audit.listener;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AuthenticationAuditListener {

    private final AuditService auditService;

    public AuthenticationAuditListener(AuditService auditService) {
        this.auditService = auditService;
    }

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        try {
            String username = extractUsername(event.getAuthentication().getPrincipal());
            String ipAddress = extractClientIp();
            auditService.log(username, "LOGIN", "Authentication", username, "User logged in successfully", ipAddress);
        } catch (Exception ignored) {}
    }

    @EventListener
    public void onAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        try {
            String username = extractUsername(event.getAuthentication().getPrincipal());
            String ipAddress = extractClientIp();
            String reason = event.getException() != null ? event.getException().getMessage() : "Bad credentials";
            auditService.log(username, "LOGIN_FAILED", "Authentication", username, "Login attempt failed: " + reason, ipAddress);
        } catch (Exception ignored) {}
    }

    @EventListener
    public void onLogoutSuccess(LogoutSuccessEvent event) {
        try {
            if (event.getAuthentication() != null) {
                String username = extractUsername(event.getAuthentication().getPrincipal());
                String ipAddress = extractClientIp();
                auditService.log(username, "LOGOUT", "Authentication", username, "User logged out", ipAddress);
            }
        } catch (Exception ignored) {}
    }

    private String extractUsername(Object principal) {
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        } else if (principal instanceof String str) {
            return str;
        }
        return "UNKNOWN";
    }

    private String extractClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String[] headers = {
                        "X-Forwarded-For",
                        "X-Real-IP",
                        "Proxy-Client-IP",
                        "WL-Proxy-Client-IP",
                        "HTTP_CLIENT_IP",
                        "HTTP_X_FORWARDED_FOR"
                };

                for (String header : headers) {
                    String ip = request.getHeader(header);
                    if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
                        return normalizeIp(ip.split(",")[0].trim());
                    }
                }

                String remoteAddr = request.getRemoteAddr();
                if (remoteAddr != null && !remoteAddr.isBlank()) {
                    return normalizeIp(remoteAddr);
                }
            }
        } catch (Exception ignored) {
        }
        return "127.0.0.1";
    }

    private String normalizeIp(String ip) {
        if (ip == null || ip.isBlank()) {
            return "127.0.0.1";
        }
        ip = ip.trim();
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }
}
