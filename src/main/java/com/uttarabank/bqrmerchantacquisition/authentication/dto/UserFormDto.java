package com.uttarabank.bqrmerchantacquisition.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFormDto {
    private Long id;
    private String employeeId;
    private String username;
    private String password;
    private String fullName;
    @Builder.Default
    private boolean enabled = true;
    private Long roleId;
    private Long branchId;

    public String getEmployeeId() {
        if (employeeId != null && !employeeId.isBlank()) return employeeId;
        return username;
    }

    public String getUsername() {
        if (username != null && !username.isBlank()) return username;
        return employeeId;
    }
}
