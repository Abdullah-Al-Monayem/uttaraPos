package com.uttarabank.bqrmerchantacquisition.system.dto;

import com.uttarabank.bqrmerchantacquisition.system.domain.ConfigurationCategory;
import com.uttarabank.bqrmerchantacquisition.system.domain.ConfigurationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemConfigurationDto {

    private Long id;
    private String configKey;
    private String displayName;
    private String configValue;
    private ConfigurationType configType;
    private String configTypeDisplayName;
    private ConfigurationCategory category;
    private String categoryDisplayName;
    private String categoryIcon;
    private String description;
    private boolean enabled;
    private boolean editable;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;
}
