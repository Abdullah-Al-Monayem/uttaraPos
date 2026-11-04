package com.uttarabank.bqrmerchantacquisition.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    private Long id;
    private String employeeId;
    private String username;
    private String fullName;
    private boolean enabled;
    private boolean passwordChangeRequired;
    private boolean locked;
    private int failedLoginAttempts;
    private java.time.LocalDateTime accountLockedUntil;
    
    private Long roleId;
    private String roleName;
    private String roleDescription;
    
    private Long branchId;
    private String branchCode;
    private String branchName;

    public String getEmployeeId() {
        if (employeeId != null && !employeeId.isBlank()) return employeeId;
        return username;
    }

    public String getUsername() {
        if (username != null && !username.isBlank()) return username;
        return employeeId;
    }

    public boolean isSystemAdmin() {
        return "admin".equalsIgnoreCase(getEmployeeId()) || (roleName != null && roleName.toUpperCase().contains("ADMIN") && !roleName.toUpperCase().contains("CD_ADMIN"));
    }

    public boolean isPrimaryAdmin() {
        return "admin".equalsIgnoreCase(getEmployeeId());
    }
}
