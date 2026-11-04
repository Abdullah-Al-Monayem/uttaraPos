package com.uttarabank.bqrmerchantacquisition.authentication.security;

import com.uttarabank.bqrmerchantacquisition.authentication.dto.LoginAttemptResult;
import com.uttarabank.bqrmerchantacquisition.authentication.service.LoginAttemptService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final LoginAttemptService loginAttemptService;

    public CustomAuthenticationFailureHandler(@org.springframework.context.annotation.Lazy LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String clientIp = resolveClientIp(request);
        String username = request.getParameter("username");

        if (exception instanceof DisabledException) {
            response.sendRedirect(request.getContextPath() + "/login?error=disabled");
            return;
        }

        if (exception instanceof LockedException) {
            response.sendRedirect(request.getContextPath() + "/login?error=locked&minutes=5");
            return;
        }

        LoginAttemptResult result = loginAttemptService.processFailedLogin(username, clientIp);

        if (result.isLocked()) {
            response.sendRedirect(request.getContextPath() + "/login?error=locked&minutes=" + result.getLockoutMinutes());
        } else if (result.isUserExists() && result.getRemainingAttempts() > 0) {
            response.sendRedirect(request.getContextPath() + "/login?error=attempts_left&remaining=" + result.getRemainingAttempts());
        } else {
            response.sendRedirect(request.getContextPath() + "/login?error=bad_credentials");
        }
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
