package com.uttarabank.bqrmerchantacquisition.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserBulkItemDto {
    private int rowIndex;
    private String employeeId;
    private String fullName;
    private String roleName;
    private String branchCode;
    private String password;
    
    // Validation / Status info: NEW, EXISTS_IN_DB, DUPLICATE_IN_FILE, INVALID
    private String status;
    private String message;
    
    // For Compare & Replace / Diff tracking
    private boolean hasChanges;
    private String existingFullName;
    private String existingRoleName;
    private String existingBranchCode;
    
    @Builder.Default
    private boolean overwrite = false;
}
