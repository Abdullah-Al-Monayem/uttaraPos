package com.uttarabank.bqrmerchantacquisition.authentication.security;

import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import org.springframework.context.annotation.Lazy;

/**
 * Filter that synchronizes active user sessions with real-time database state (Roles & Permissions).
 * Ensures newly granted/revoked permissions immediately reflect in Thymeleaf UI and access controls without requiring logout.
 */
@Component
public class DynamicSecurityContextFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;
    private final SystemConfigurationService systemConfigurationService;

    public DynamicSecurityContextFilter(UserRepository userRepository,
                                        @Lazy SystemConfigurationService systemConfigurationService) {
        this.userRepository = userRepository;
        this.systemConfigurationService = systemConfigurationService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/css/") ||
               path.startsWith("/js/") ||
               path.startsWith("/images/") ||
               path.startsWith("/vendor/") ||
               path.startsWith("/favicon.ico") ||
               path.equals("/login") ||
               path.equals("/logout");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
            String username = authentication.getName();
            Optional<User> userOpt = userRepository.findByEmployeeId(username);

            if (userOpt.isEmpty() || !userOpt.get().isEnabled() || 
                (userOpt.get().getRole() != null && !userOpt.get().getRole().isStatus())) {
                // User account deleted, disabled, or role deactivated in DB -> Invalidate active session immediately
                SecurityContextHolder.clearContext();
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                response.sendRedirect(request.getContextPath() + "/login?disabled=true");
                return;
            }

            User freshUser = userOpt.get();
            CustomUserDetails updatedDetails = new CustomUserDetails(freshUser);

            // Reconstruct authentication token with latest GrantedAuthorities and updated CustomUserDetails
            UsernamePasswordAuthenticationToken updatedAuth = new UsernamePasswordAuthenticationToken(
                    updatedDetails,
                    authentication.getCredentials(),
                    updatedDetails.getAuthorities()
            );
            updatedAuth.setDetails(authentication.getDetails());

            SecurityContextHolder.getContext().setAuthentication(updatedAuth);

            // Dynamically synchronize HttpSession maxInactiveInterval with database configuration
            HttpSession session = request.getSession(false);
            if (session != null) {
                int timeoutMinutes = 30;
                try {
                    String val = systemConfigurationService.getConfigValue("SECURITY_SESSION_TIMEOUT_MINUTES", "30");
                    timeoutMinutes = Integer.parseInt(val.trim());
                } catch (Exception ignored) {}
                session.setMaxInactiveInterval(Math.max(60, timeoutMinutes * 60));
            }
        }

        filterChain.doFilter(request, response);
    }
}
