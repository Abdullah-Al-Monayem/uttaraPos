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
public class RoleFormDto {
    private Long id;
    private String name;
    private String description;
    
    @Builder.Default
    private boolean status = true;

    @Builder.Default
    private List<Long> permissionIds = new ArrayList<>();
}
