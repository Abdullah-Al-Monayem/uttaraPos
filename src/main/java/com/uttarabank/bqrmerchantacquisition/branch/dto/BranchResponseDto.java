package com.uttarabank.bqrmerchantacquisition.branch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchResponseDto {
    private Long id;
    private String branchCode;
    private String branchName;
    private String zoneId;
    private String zoneName;
    private String routingNumber;
    private String district;
    private String address;
    private String phone;
    private String email;
    private boolean status;
    private long assignedUsersCount;
}
