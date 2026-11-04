package com.uttarabank.bqrmerchantacquisition.authentication.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ForcePasswordChangeInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
            if (userDetails.isPasswordChangeRequired()) {
                String uri = request.getRequestURI();
                String contextPath = request.getContextPath();
                if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
                    uri = uri.substring(contextPath.length());
                }

                // Whitelisted paths during mandatory initial password change
                if (!uri.startsWith("/force-change-password")
                        && !uri.startsWith("/logout")
                        && !uri.startsWith("/css")
                        && !uri.startsWith("/js")
                        && !uri.startsWith("/images")
                        && !uri.startsWith("/vendor")
                        && !uri.startsWith("/favicon.ico")
                        && !uri.startsWith("/error")) {
                    response.sendRedirect(request.getContextPath() + "/force-change-password");
                    return false;
                }
            }
        }
        return true;
    }
}
