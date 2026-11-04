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
public class ModulePermissionsGroupDto {
    private String moduleName;
    private String moduleIcon;
    private String description;
    @Builder.Default
    private List<PermissionDto> permissions = new ArrayList<>();
}
