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
    private String zoneId;
    private String zoneName;

    public String getEmployeeId() {
        if (employeeId != null && !employeeId.isBlank()) return employeeId;
        return username;
    }

    public String getUsername() {
        if (username != null && !username.isBlank()) return username;
        return employeeId;
    }

    public boolean isSystemAdmin() {
        if ("admin".equalsIgnoreCase(getEmployeeId())) return true;
        if (roleName == null) return false;
        String rn = roleName.trim().toUpperCase();
        return rn.equals("ADMIN") || rn.equals("ROLE_ADMIN")
                || rn.equals("SUPER_ADMIN") || rn.equals("ROLE_SUPER_ADMIN")
                || rn.equals("SYSTEM ADMINISTRATOR");
    }

    public boolean isPrimaryAdmin() {
        return "admin".equalsIgnoreCase(getEmployeeId());
    }
}
