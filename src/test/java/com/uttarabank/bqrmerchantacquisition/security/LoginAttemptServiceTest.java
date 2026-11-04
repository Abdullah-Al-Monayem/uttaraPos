package com.uttarabank.bqrmerchantacquisition.security;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.BlockedIpDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.LoginAttemptResult;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.service.LoginAttemptServiceImpl;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginAttemptServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private SystemConfigurationService configService;

    private LoginAttemptServiceImpl loginAttemptService;

    @BeforeEach
    void setUp() {
        loginAttemptService = new LoginAttemptServiceImpl(userRepository, auditService, configService);
        lenient().when(configService.getConfigValue(eq("SECURITY_MAX_LOGIN_ATTEMPTS"), anyString())).thenReturn("5");
        lenient().when(configService.getConfigValue(eq("SECURITY_LOCKOUT_DURATION_MINUTES"), anyString())).thenReturn("5");
        lenient().when(configService.getConfigValue(eq("SECURITY_RATE_LIMIT_MAX_PER_MINUTE"), anyString())).thenReturn("10");
        lenient().when(configService.isFeatureEnabled(eq("SECURITY_RATE_LIMIT_ENABLED"))).thenReturn(true);
        lenient().when(configService.isFeatureEnabled(eq("SECURITY_PROGRESSIVE_DELAY_ENABLED"))).thenReturn(false);
    }

    @Test
    @DisplayName("Failed login should increment attempts and calculate remaining attempts")
    void testFailedLogin_IncrementsAttempts() {
        User user = User.builder().id(10L).employeeId("EMP001").failedLoginAttempts(0).build();
        when(userRepository.findByUsername("EMP001")).thenReturn(Optional.of(user));

        LoginAttemptResult result = loginAttemptService.processFailedLogin("EMP001", "10.0.0.5");

        assertFalse(result.isLocked());
        assertEquals(4, result.getRemainingAttempts());
        assertEquals(1, user.getFailedLoginAttempts());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("5th consecutive failed login should lock the user account for 5 minutes")
    void testFailedLogin_LocksAccountAtThreshold() {
        User user = User.builder().id(10L).employeeId("EMP001").failedLoginAttempts(4).build();
        when(userRepository.findByUsername("EMP001")).thenReturn(Optional.of(user));

        LoginAttemptResult result = loginAttemptService.processFailedLogin("EMP001", "10.0.0.5");

        assertTrue(result.isLocked());
        assertEquals(5, result.getLockoutMinutes());
        assertEquals(5, user.getFailedLoginAttempts());
        assertTrue(user.isAccountLocked());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Successful login should reset failed attempts and clear lockout")
    void testSuccessfulLogin_ResetsAttempts() {
        User user = User.builder().id(10L).employeeId("EMP001").failedLoginAttempts(3).build();
        when(userRepository.findByUsername("EMP001")).thenReturn(Optional.of(user));

        loginAttemptService.processSuccessfulLogin("EMP001", "10.0.0.5");

        assertEquals(0, user.getFailedLoginAttempts());
        assertNull(user.getAccountLockedUntil());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("IP exceeding rate limit should be blocked and can be manually unblocked")
    void testIpRateLimiting_BlockAndUnblock() {
        String testIp = "198.51.100.42";

        // Simulate 12 rapid requests from test IP
        for (int i = 0; i < 12; i++) {
            loginAttemptService.recordIpRequest(testIp);
        }

        assertTrue(loginAttemptService.isIpBlocked(testIp));
        List<BlockedIpDto> blocked = loginAttemptService.getBlockedIps();
        assertFalse(blocked.isEmpty());
        assertEquals(testIp, blocked.get(0).getIpAddress());

        // Admin unblocks IP
        boolean unblocked = loginAttemptService.unblockIp(testIp, "superadmin");
        assertTrue(unblocked);
        assertFalse(loginAttemptService.isIpBlocked(testIp));
    }
}
