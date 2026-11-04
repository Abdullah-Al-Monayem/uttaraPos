package com.uttarabank.bqrmerchantacquisition.system.dto;

import com.uttarabank.bqrmerchantacquisition.system.domain.ConfigurationCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigurationGroupDto {

    private ConfigurationCategory category;
    private String categoryName;
    private String displayName;
    private String icon;
    private String description;
    private int totalCount;
    private int enabledCount;
    private List<SystemConfigurationDto> configurations;
}
