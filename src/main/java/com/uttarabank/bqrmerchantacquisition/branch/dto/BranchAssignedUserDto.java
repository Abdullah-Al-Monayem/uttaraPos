package com.uttarabank.bqrmerchantacquisition.branch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchAssignedUserDto {
    private Long id;
    private String employeeId;
    private String fullName;
    private String roleName;
    private boolean enabled;
}
