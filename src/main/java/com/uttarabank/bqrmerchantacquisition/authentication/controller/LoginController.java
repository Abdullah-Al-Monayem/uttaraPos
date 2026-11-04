package com.uttarabank.bqrmerchantacquisition.authentication.controller;

import com.uttarabank.bqrmerchantacquisition.authentication.security.CustomUserDetails;
import com.uttarabank.bqrmerchantacquisition.authentication.service.UserManagementService;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    private final UserManagementService userManagementService;

    public LoginController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping("/")
    public String rootRedirect(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }

    @GetMapping({"/login", "/login/"})
    public String login() {
        return "authentication/login";
    }

    @GetMapping({"/login/admin", "/login/admin/"})
    public String adminLogin() {
        return "authentication/admin-login";
    }

    @GetMapping("/force-change-password")
    public String forceChangePasswordPage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            return "redirect:/login";
        }

        if (!userDetails.isPasswordChangeRequired()) {
            return "redirect:/dashboard";
        }

        model.addAttribute("fullName", getDisplayName(userDetails));
        model.addAttribute("employeeId", userDetails.getUsername());
        return "authentication/force-change-password";
    }

    private String getDisplayName(CustomUserDetails userDetails) {
        if (userDetails == null) return "User";
        String name = userDetails.getFullName();
        if (name == null || name.isBlank() || name.toUpperCase().startsWith("ROLE_")) {
            if (userDetails.getUser() != null && userDetails.getUser().getRole() != null) {
                String roleDesc = userDetails.getUser().getRole().getDescription();
                if (roleDesc != null && !roleDesc.isBlank()) return roleDesc;
                String roleName = userDetails.getUser().getRole().getName();
                if (roleName != null && !roleName.isBlank()) {
                    return roleName.replace("ROLE_", "").replace("_", " ");
                }
            }
            return userDetails.getUsername();
        }
        return name;
    }

    @PostMapping("/force-change-password")
    public String handleForceChangePassword(
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            return "redirect:/login";
        }

        String username = userDetails.getUsername();
        model.addAttribute("fullName", getDisplayName(userDetails));
        model.addAttribute("employeeId", username);

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "New password and confirm password do not match.");
            return "authentication/force-change-password";
        }

        com.uttarabank.bqrmerchantacquisition.util.PasswordPolicyValidator.ValidationResult valResult =
                com.uttarabank.bqrmerchantacquisition.util.PasswordPolicyValidator.validate(newPassword != null ? newPassword.trim() : null);
        if (!valResult.isValid()) {
            model.addAttribute("errorMessage", valResult.getErrorMessage());
            return "authentication/force-change-password";
        }

        if (newPassword.trim().equals(currentPassword.trim())) {
            model.addAttribute("errorMessage", "New password cannot be the same as your initial temporary password.");
            return "authentication/force-change-password";
        }

        try {
            User updatedUser = userManagementService.forceChangePassword(username, currentPassword, newPassword);

            // Re-authenticate in current session with updated CustomUserDetails (passwordChangeRequired = false)
            CustomUserDetails newPrincipal = new CustomUserDetails(updatedUser);
            UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
                    newPrincipal,
                    auth.getCredentials(),
                    newPrincipal.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(newAuth);

            HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            }

            redirectAttributes.addFlashAttribute("successMessage", "Your password has been changed successfully! Welcome to the system.");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "authentication/force-change-password";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "An error occurred while changing your password. Please try again.");
            return "authentication/force-change-password";
        }
    }
}
