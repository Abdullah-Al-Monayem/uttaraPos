package com.uttarabank.bqrmerchantacquisition.posterminal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantPosSummaryDto {
    private Long applicationId;
    private String applicationNo;
    private String merchantName;
    private String ownerName;
    private String contactNo;
    private String companyAddress;
    private String district;
    private Long branchId;
    private String branchName;
    private String branchCode;
    private int totalPosCount;
    private int activePosCount;
    private int pendingPosCount;
}

