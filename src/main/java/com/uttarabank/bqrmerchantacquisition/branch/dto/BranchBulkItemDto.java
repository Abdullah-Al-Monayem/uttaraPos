package com.uttarabank.bqrmerchantacquisition.branch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchBulkItemDto {
    private int rowIndex;
    private String branchCode;
    private String branchName;
    private String zoneId;
    private String zoneName;
    private String routingNumber;
    private String district;
    private String address;
    private String phone;
    private String email;
    private String status; // "NEW", "EXISTS_IN_DB", "DUPLICATE_IN_FILE", "INVALID"
    private String message;
    
    // Compare & Replace tracking fields
    private String existingBranchName;
    private String existingZoneName;
    private String existingAddress;
    private boolean hasChanges;
    private boolean overwrite;
}
