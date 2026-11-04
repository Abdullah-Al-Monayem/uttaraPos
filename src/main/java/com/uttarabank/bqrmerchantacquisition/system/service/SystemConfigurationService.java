package com.uttarabank.bqrmerchantacquisition.system.service;

import com.uttarabank.bqrmerchantacquisition.system.dto.ConfigurationGroupDto;
import com.uttarabank.bqrmerchantacquisition.system.dto.SystemConfigurationDto;
import com.uttarabank.bqrmerchantacquisition.system.dto.SystemConfigurationFormDto;

import java.util.List;
import java.util.Map;

public interface SystemConfigurationService {

    List<SystemConfigurationDto> getAllConfigurations();

    List<ConfigurationGroupDto> getGroupedConfigurations();

    List<SystemConfigurationDto> searchConfigurations(String category, String searchTerm);

    SystemConfigurationDto getConfigurationById(Long id);

    SystemConfigurationDto getConfigurationByKey(String configKey);

    boolean isFeatureEnabled(String configKey);

    String getConfigValue(String configKey, String defaultValue);

    SystemConfigurationDto createConfiguration(SystemConfigurationFormDto formDto, String username);

    SystemConfigurationDto updateConfiguration(Long id, SystemConfigurationFormDto formDto, String username);

    SystemConfigurationDto toggleStatus(Long id, String username);

    SystemConfigurationDto setFeatureStatus(String configKey, Boolean enabled, String username);

    SystemConfigurationDto setConfigValue(String configKey, String value, String username);

    void deleteConfiguration(Long id, String username);

    Map<String, Object> getConfigurationMetrics();

    long getMaxFileSizeInBytes(String valueKey, String unitKey, long defaultValue, String defaultUnit);

    String getMaxFileSizeFormatted(String valueKey, String unitKey, String defaultValue, String defaultUnit);

    long getAppFormMaxFileSizeBytes();

    String getAppFormMaxFileSizeFormatted();

    long getQrMaxFileSizeBytes();

    String getQrMaxFileSizeFormatted();
}
