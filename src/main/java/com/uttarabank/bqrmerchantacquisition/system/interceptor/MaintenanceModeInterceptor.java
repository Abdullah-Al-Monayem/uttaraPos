package com.uttarabank.bqrmerchantacquisition.system.interceptor;

import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import com.uttarabank.bqrmerchantacquisition.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class MaintenanceModeInterceptor implements HandlerInterceptor {

    private final SystemConfigurationService systemConfigurationService;
    private volatile boolean cachedMaintenanceStatus = false;
    private volatile long lastCacheCheckTime = 0;
    private static final long CACHE_TTL_MS = 2000; // 2 seconds cache

    public MaintenanceModeInterceptor(@org.springframework.context.annotation.Lazy SystemConfigurationService systemConfigurationService) {
        this.systemConfigurationService = systemConfigurationService;
    }

    private boolean isMaintenanceModeActive() {
        long now = System.currentTimeMillis();
        if (now - lastCacheCheckTime > CACHE_TTL_MS) {
            try {
                cachedMaintenanceStatus = systemConfigurationService.isFeatureEnabled("SYSTEM_MAINTENANCE_MODE");
                lastCacheCheckTime = now;
            } catch (Exception ignored) {
            }
        }
        return cachedMaintenanceStatus;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String pathWithoutContext = uri.substring(contextPath.length());
        
        // Normalize trailing slashes for consistent interceptor logic
        if (pathWithoutContext.endsWith("/") && pathWithoutContext.length() > 1) {
            pathWithoutContext = pathWithoutContext.substring(0, pathWithoutContext.length() - 1);
        }

        String method = request.getMethod();

        // Always allow static resources, error pages, logout, and maintenance page
        if (pathWithoutContext.equals("/maintenance")
                || pathWithoutContext.equals("/logout")
                || pathWithoutContext.startsWith("/error")
                || pathWithoutContext.startsWith("/css/")
                || pathWithoutContext.startsWith("/js/")
                || pathWithoutContext.startsWith("/images/")
                || pathWithoutContext.startsWith("/vendor/")
                || pathWithoutContext.equals("/favicon.ico")) {
            return true;
        }

        // Check if Maintenance Mode is active (using fast in-memory TTL cache)
        boolean isMaintenanceActive = isMaintenanceModeActive();

        // When maintenance is NOT active, allow normal login and all traffic
        if (!isMaintenanceActive) {
            return true;
        }

        // When maintenance IS active:
        // 1. Allow Super Admin Login URL (/login/admin) and login form authentication (POST /login)
        if (pathWithoutContext.equals("/login/admin") || (pathWithoutContext.equals("/login") && "POST".equalsIgnoreCase(method))) {
            return true;
        }

        // 2. System Administrators (ADMIN / ROLE_ADMIN) have unrestricted access during maintenance
        if (SecurityUtils.hasAuthority("ADMIN") || SecurityUtils.hasAuthority("ROLE_ADMIN")) {
            return true;
        }

        // 3. For AJAX / REST API calls, return HTTP 503 Service Unavailable
        String requestedWith = request.getHeader("X-Requested-With");
        String acceptHeader = request.getHeader("Accept");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith) || (acceptHeader != null && acceptHeader.contains("application/json"))) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"status\":503,\"message\":\"System is currently undergoing maintenance. Please try again later.\"}");
            return false;
        }

        // 4. Redirect all regular requests (including GET /login) directly to /maintenance
        response.sendRedirect(contextPath + "/maintenance");
        return false;
    }
}
