package com.uttarabank.bqrmerchantacquisition.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionDto {
    private Long id;
    private String code;
    private String name;
    private String module;
    private String actionType;
    private String description;
}
