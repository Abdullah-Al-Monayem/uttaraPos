package com.uttarabank.bqrmerchantacquisition.authentication.service;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.BlockedIpDto;
import com.uttarabank.bqrmerchantacquisition.authentication.dto.LoginAttemptResult;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final UserRepository userRepository;
    private final AuditService auditService;
    private final SystemConfigurationService configService;

    // IP rate-limiting in-memory sliding window
    private final ConcurrentHashMap<String, Deque<Long>> ipRequestTimestamps = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, BlockedIpInfo> blockedIps = new ConcurrentHashMap<>();

    private static class BlockedIpInfo {
        final String ipAddress;
        final int requestCount;
        final LocalDateTime blockedAt;
        final LocalDateTime blockedUntil;
        final String reason;

        BlockedIpInfo(String ipAddress, int requestCount, LocalDateTime blockedAt, LocalDateTime blockedUntil, String reason) {
            this.ipAddress = ipAddress;
            this.requestCount = requestCount;
            this.blockedAt = blockedAt;
            this.blockedUntil = blockedUntil;
            this.reason = reason;
        }

        boolean isExpired() {
            return LocalDateTime.now().isAfter(blockedUntil);
        }

        long getRemainingSeconds() {
            long sec = Duration.between(LocalDateTime.now(), blockedUntil).toSeconds();
            return Math.max(0, sec);
        }
    }

    public LoginAttemptServiceImpl(UserRepository userRepository,
                                   AuditService auditService,
                                   @org.springframework.context.annotation.Lazy SystemConfigurationService configService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.configService = configService;
    }

    @Override
    @Transactional
    public void processSuccessfulLogin(String username, String clientIp) {
        if (username != null && !username.isBlank()) {
            userRepository.findByUsername(username.trim()).ifPresent(user -> {
                if (user.getFailedLoginAttempts() > 0 || user.getAccountLockedUntil() != null) {
                    user.resetFailedAttempts();
                    userRepository.save(user);
                }
            });
        }
        if (clientIp != null) {
            ipRequestTimestamps.remove(clientIp);
            blockedIps.remove(clientIp);
        }
        auditService.log(username != null ? username : "UNKNOWN", "LOGIN_SUCCESS", "User", null, "User successfully logged in", clientIp);
    }

    @Override
    @Transactional
    public LoginAttemptResult processFailedLogin(String username, String clientIp) {
        int maxAttempts = parseConfigInt("SECURITY_MAX_LOGIN_ATTEMPTS", 5);
        int lockoutMinutes = parseConfigInt("SECURITY_LOCKOUT_DURATION_MINUTES", 5);
        boolean progressiveDelayEnabled = configService.isFeatureEnabled("SECURITY_PROGRESSIVE_DELAY_ENABLED");

        if (username == null || username.isBlank()) {
            auditService.log("ANONYMOUS", "LOGIN_FAILED", "User", null, "Failed login attempt with empty username", clientIp);
            return LoginAttemptResult.unknownUser(username);
        }

        String normalizedUsername = username.trim();
        Optional<User> userOpt = userRepository.findByUsername(normalizedUsername);

        if (userOpt.isEmpty()) {
            applyProgressiveDelay(progressiveDelayEnabled, 2);
            auditService.log(normalizedUsername, "LOGIN_FAILED", "User", null, "Failed login attempt for non-existent user '" + normalizedUsername + "'", clientIp);
            return LoginAttemptResult.unknownUser(normalizedUsername);
        }

        User user = userOpt.get();

        // If previously locked but lock period has now expired, reset failed attempts
        if (user.getAccountLockedUntil() != null && LocalDateTime.now().isAfter(user.getAccountLockedUntil())) {
            user.resetFailedAttempts();
        }

        user.incrementFailedAttempts();
        int attempts = user.getFailedLoginAttempts();

        // Apply progressive delay based on consecutive failed attempts
        applyProgressiveDelay(progressiveDelayEnabled, attempts);

        if (attempts >= maxAttempts) {
            user.lockAccount(lockoutMinutes);
            userRepository.save(user);

            auditService.log(normalizedUsername, "ACCOUNT_LOCKED", "User",
                    user.getId() != null ? String.valueOf(user.getId()) : null,
                    "Account locked for " + lockoutMinutes + " minutes after " + attempts + " consecutive failed login attempts",
                    clientIp);

            log.warn("Account [{}] has been locked for {} minutes due to {} failed attempts from IP [{}]",
                    normalizedUsername, lockoutMinutes, attempts, clientIp);

            return LoginAttemptResult.locked(normalizedUsername, lockoutMinutes);
        } else {
            userRepository.save(user);
            int remaining = maxAttempts - attempts;

            auditService.log(normalizedUsername, "LOGIN_FAILED", "User",
                    user.getId() != null ? String.valueOf(user.getId()) : null,
                    "Failed login attempt (" + attempts + "/" + maxAttempts + "). " + remaining + " attempts remaining before account lock",
                    clientIp);

            return LoginAttemptResult.failed(normalizedUsername, remaining);
        }
    }

    private void applyProgressiveDelay(boolean enabled, int failedAttempts) {
        if (!enabled || failedAttempts < 2) {
            return;
        }
        try {
            long delayMs;
            if (failedAttempts >= 4) {
                delayMs = 3000;
            } else if (failedAttempts == 3) {
                delayMs = 2000;
            } else {
                delayMs = 1000;
            }
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public boolean isIpBlocked(String clientIp) {
        if (clientIp == null || clientIp.isBlank() || isLocalAddress(clientIp)) {
            return false;
        }

        boolean rateLimitEnabled = configService.isFeatureEnabled("SECURITY_RATE_LIMIT_ENABLED");
        if (!rateLimitEnabled) {
            return false;
        }

        BlockedIpInfo info = blockedIps.get(clientIp);
        if (info != null) {
            if (info.isExpired()) {
                blockedIps.remove(clientIp);
                ipRequestTimestamps.remove(clientIp);
                return false;
            }
            return true;
        }
        return false;
    }

    @Override
    public void recordIpRequest(String clientIp) {
        if (clientIp == null || clientIp.isBlank() || isLocalAddress(clientIp)) {
            return;
        }

        boolean rateLimitEnabled = configService.isFeatureEnabled("SECURITY_RATE_LIMIT_ENABLED");
        if (!rateLimitEnabled) {
            return;
        }

        int maxPerMin = parseConfigInt("SECURITY_RATE_LIMIT_MAX_PER_MINUTE", 10);
        int blockMins = parseConfigInt("SECURITY_LOCKOUT_DURATION_MINUTES", 5);

        long now = System.currentTimeMillis();
        long windowStart = now - 60_000L; // 1 minute sliding window

        Deque<Long> timestamps = ipRequestTimestamps.computeIfAbsent(clientIp, k -> new ConcurrentLinkedDeque<>());
        timestamps.addLast(now);

        // Remove timestamps older than 1 minute
        while (!timestamps.isEmpty() && timestamps.peekFirst() < windowStart) {
            timestamps.pollFirst();
        }

        if (timestamps.size() > maxPerMin) {
            LocalDateTime blockedUntil = LocalDateTime.now().plusMinutes(blockMins);
            BlockedIpInfo info = new BlockedIpInfo(clientIp, timestamps.size(), LocalDateTime.now(), blockedUntil,
                    "Exceeded " + maxPerMin + " login requests per minute");
            blockedIps.put(clientIp, info);

            auditService.log("SYSTEM", "LOGIN_RATE_LIMITED", "Security", null,
                    "Client IP '" + clientIp + "' temporarily blocked for " + blockMins + " minutes (" + timestamps.size() + " req/min)",
                    clientIp);

            log.warn("Rate limit triggered for IP [{}]: {} requests in 1 minute. Blocked until {}",
                    clientIp, timestamps.size(), blockedUntil);
        }
    }

    @Override
    public List<BlockedIpDto> getBlockedIps() {
        cleanupExpiredBlockedIps();
        return blockedIps.values().stream()
                .map(info -> BlockedIpDto.builder()
                        .ipAddress(info.ipAddress)
                        .requestCount(info.requestCount)
                        .blockedAt(info.blockedAt)
                        .blockedUntil(info.blockedUntil)
                        .remainingSeconds(info.getRemainingSeconds())
                        .reason(info.reason)
                        .build())
                .sorted(Comparator.comparing(BlockedIpDto::getBlockedAt).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public boolean unblockIp(String clientIp, String adminUsername) {
        if (clientIp == null || clientIp.isBlank()) {
            return false;
        }
        String ip = clientIp.trim();
        blockedIps.remove(ip);
        ipRequestTimestamps.remove(ip);

        auditService.log(adminUsername != null ? adminUsername : "ADMIN", "IP_UNBLOCKED", "Security", null,
                "Client IP '" + ip + "' was manually unblocked", null);

        log.info("Admin [{}] manually unblocked IP [{}]", adminUsername, ip);
        return true;
    }

    @Override
    public void unblockAllIps(String adminUsername) {
        int count = blockedIps.size();
        blockedIps.clear();
        ipRequestTimestamps.clear();

        auditService.log(adminUsername != null ? adminUsername : "ADMIN", "ALL_IPS_UNBLOCKED", "Security", null,
                "All blocked client IPs (" + count + ") were cleared", null);

        log.info("Admin [{}] manually cleared all ({}) blocked IPs", adminUsername, count);
    }

    private void cleanupExpiredBlockedIps() {
        blockedIps.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    private int parseConfigInt(String key, int fallback) {
        try {
            String val = configService.getConfigValue(key, String.valueOf(fallback));
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private boolean isLocalAddress(String ip) {
        return "0:0:0:0:0:0:0:1".equals(ip) || "127.0.0.1".equals(ip) || "localhost".equalsIgnoreCase(ip);
    }
}
