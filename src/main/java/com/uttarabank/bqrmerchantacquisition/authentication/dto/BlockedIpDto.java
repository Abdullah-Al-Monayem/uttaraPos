package com.uttarabank.bqrmerchantacquisition.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlockedIpDto {
    private String ipAddress;
    private int requestCount;
    private LocalDateTime blockedAt;
    private LocalDateTime blockedUntil;
    private long remainingSeconds;
    private String reason;
}
