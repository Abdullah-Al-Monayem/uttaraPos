package com.uttarabank.bqrmerchantacquisition.util;

import com.uttarabank.bqrmerchantacquisition.authentication.security.CustomUserDetails;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Utility class for accessing Spring Security principal and authentication context.
 */
public final class SecurityUtils {

    private SecurityUtils() {
        // Utility class
    }

    /**
     * Get the current authenticated User domain entity from the SecurityContext.
     */
    public static Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !("anonymousUser".equals(authentication.getPrincipal()))) {
            if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
                return Optional.ofNullable(userDetails.getUser());
            }
        }
        return Optional.empty();
    }

    /**
     * Get the current authenticated employee username / ID.
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !("anonymousUser".equals(authentication.getPrincipal()))) {
            return authentication.getName();
        }
        return "SYSTEM";
    }

    /**
     * Get the current user's role name (without ROLE_ prefix).
     */
    public static String getCurrentUserRole() {
        return getCurrentUser()
                .map(User::getRole)
                .map(role -> role.getName() != null ? role.getName().replace("ROLE_", "") : "USER")
                .orElseGet(() -> {
                    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                    if (authentication != null) {
                        return authentication.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .filter(a -> a.startsWith("ROLE_"))
                                .map(a -> a.replace("ROLE_", ""))
                                .findFirst()
                                .orElse("USER");
                    }
                    return "ANONYMOUS";
                });
    }

    /**
     * Check if the current user has a specific GrantedAuthority / Permission.
     */
    public static boolean hasAuthority(String authority) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(granted -> granted.getAuthority().equalsIgnoreCase(authority) 
                        || granted.getAuthority().equalsIgnoreCase("ROLE_" + authority));
    }
}
