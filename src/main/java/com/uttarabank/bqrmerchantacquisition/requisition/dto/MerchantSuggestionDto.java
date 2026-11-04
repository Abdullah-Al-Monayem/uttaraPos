package com.uttarabank.bqrmerchantacquisition.requisition.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantSuggestionDto {
    private Long applicationId;
    private String applicationNo;
    private String merchantName;
    private String branchName;
    private Long branchId;
}

