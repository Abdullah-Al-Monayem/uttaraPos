package com.uttarabank.bqrmerchantacquisition.export.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchItemResponseDto {
    private Long id;
    private Long applicationId;
    private String applicationNo;
    private String merchantName;
    private String ownerName;
    private String settlementAccount;
    private String contactNo;
    private String branchName;
    private int terminalCount;
    private String status;
    private String statusDisplayName;
    private String statusBadgeClass;
    private LocalDateTime createdAt;
}
