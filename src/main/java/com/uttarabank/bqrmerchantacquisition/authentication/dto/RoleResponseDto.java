package com.uttarabank.bqrmerchantacquisition.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleResponseDto {
    private Long id;
    private String name;
    private String description;
    private boolean status;
    private long assignedUsersCount;
    
    @Builder.Default
    private List<PermissionDto> permissions = new ArrayList<>();

    @Builder.Default
    private List<String> permissionCodes = new ArrayList<>();

    public int getPermissionCount() {
        return permissions != null ? permissions.size() : 0;
    }
}
