package com.uttarabank.bqrmerchantacquisition.system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemConfigurationFormDto {

    private Long id;
    private String configKey;
    private String displayName;
    private String configValue;
    private String configType; // BOOLEAN, STRING, NUMBER, JSON
    private String category;   // FEATURE_FLAG, APPLICATION, SECURITY, NOTIFICATION, SYSTEM
    private String description;
    private Boolean enabled;
}
