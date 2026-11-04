package com.uttarabank.bqrmerchantacquisition.system.service;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.system.domain.ConfigurationCategory;
import com.uttarabank.bqrmerchantacquisition.system.domain.ConfigurationType;
import com.uttarabank.bqrmerchantacquisition.system.domain.SystemConfiguration;
import com.uttarabank.bqrmerchantacquisition.system.dto.ConfigurationGroupDto;
import com.uttarabank.bqrmerchantacquisition.system.dto.SystemConfigurationDto;
import com.uttarabank.bqrmerchantacquisition.system.dto.SystemConfigurationFormDto;
import com.uttarabank.bqrmerchantacquisition.system.repository.SystemConfigurationRepository;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SystemConfigurationServiceImpl implements SystemConfigurationService {

    private final SystemConfigurationRepository repository;
    private final AuditService auditService;

    public SystemConfigurationServiceImpl(SystemConfigurationRepository repository,
                                         @org.springframework.context.annotation.Lazy AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemConfigurationDto> getAllConfigurations() {
        return repository.findAllByOrderByCategoryAscDisplayNameAsc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConfigurationGroupDto> getGroupedConfigurations() {
        List<SystemConfiguration> all = repository.findAllByOrderByCategoryAscDisplayNameAsc();
        Map<ConfigurationCategory, List<SystemConfiguration>> grouped = all.stream()
                .collect(Collectors.groupingBy(SystemConfiguration::getCategory, LinkedHashMap::new, Collectors.toList()));

        List<ConfigurationGroupDto> result = new ArrayList<>();
        for (ConfigurationCategory cat : ConfigurationCategory.values()) {
            List<SystemConfiguration> items = grouped.getOrDefault(cat, Collections.emptyList());
            List<SystemConfigurationDto> dtos = items.stream().map(this::mapToDto).collect(Collectors.toList());
            int enabledCount = (int) items.stream().filter(SystemConfiguration::isEnabled).count();

            result.add(ConfigurationGroupDto.builder()
                    .category(cat)
                    .categoryName(cat.name())
                    .displayName(cat.getDisplayName())
                    .icon(cat.getIcon())
                    .description(cat.getDescription())
                    .totalCount(items.size())
                    .enabledCount(enabledCount)
                    .configurations(dtos)
                    .build());
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemConfigurationDto> searchConfigurations(String category, String searchTerm) {
        ConfigurationCategory cat = null;
        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL")) {
            cat = ConfigurationCategory.fromString(category);
        }
        return repository.searchConfigurations(cat, searchTerm).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SystemConfigurationDto getConfigurationById(Long id) {
        SystemConfiguration config = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Configuration not found with ID: " + id));
        return mapToDto(config);
    }

    @Override
    @Transactional(readOnly = true)
    public SystemConfigurationDto getConfigurationByKey(String configKey) {
        SystemConfiguration config = repository.findByConfigKey(configKey)
                .orElseThrow(() -> new ResourceNotFoundException("Configuration not found with key: " + configKey));
        return mapToDto(config);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFeatureEnabled(String configKey) {
        try {
            return repository.findByConfigKey(configKey)
                    .map(SystemConfiguration::isEnabled)
                    .orElseGet(() -> {
                        if ("FEATURE_REMOTE_BRANCH".equals(configKey)) return true;
                        if ("FEATURE_OWN_ACCOUNT_PAYMENT_METHOD".equals(configKey)) return true;
                        if ("FEATURE_IBFT_PAYMENT_METHOD".equals(configKey)) return false;
                        if ("FEATURE_MDR_EDITABLE".equals(configKey)) return false;
                        if ("FEATURE_MDR_ON_US_ACCOUNT_EDITABLE".equals(configKey)) return false;
                        if ("FEATURE_MDR_ON_US_CREDIT_EDITABLE".equals(configKey)) return false;
                        if ("FEATURE_MDR_OTHER_ACCOUNT_EDITABLE".equals(configKey)) return false;
                        if ("FEATURE_MDR_OTHER_CREDIT_EDITABLE".equals(configKey)) return false;
                        return false;
                    });
        } catch (Exception e) {
            if ("FEATURE_REMOTE_BRANCH".equals(configKey)) return true;
            if ("FEATURE_OWN_ACCOUNT_PAYMENT_METHOD".equals(configKey)) return true;
            if ("FEATURE_IBFT_PAYMENT_METHOD".equals(configKey)) return false;
            if ("FEATURE_MDR_EDITABLE".equals(configKey)) return false;
            if ("FEATURE_MDR_ON_US_ACCOUNT_EDITABLE".equals(configKey)) return false;
            if ("FEATURE_MDR_ON_US_CREDIT_EDITABLE".equals(configKey)) return false;
            if ("FEATURE_MDR_OTHER_ACCOUNT_EDITABLE".equals(configKey)) return false;
            if ("FEATURE_MDR_OTHER_CREDIT_EDITABLE".equals(configKey)) return false;
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getConfigValue(String configKey, String defaultValue) {
        return repository.findByConfigKey(configKey)
                .map(SystemConfiguration::getConfigValue)
                .filter(v -> v != null && !v.isBlank())
                .orElse(defaultValue);
    }

    @Override
    @Transactional
    public SystemConfigurationDto createConfiguration(SystemConfigurationFormDto formDto, String username) {
        String key = formDto.getConfigKey() != null ? formDto.getConfigKey().trim().toUpperCase().replaceAll("[^A-Z0-9_]", "_") : "";
        if (key.isBlank()) {
            throw new BusinessException("Configuration key cannot be empty.");
        }

        if (repository.existsByConfigKey(key)) {
            throw new BusinessException("A configuration parameter or feature with key '" + key + "' already exists.");
        }

        ConfigurationCategory category = ConfigurationCategory.fromString(formDto.getCategory());
        ConfigurationType configType = ConfigurationType.fromString(formDto.getConfigType());
        boolean isEnabled = formDto.getEnabled() != null ? formDto.getEnabled() : true;

        String configValue = formDto.getConfigValue();
        if (configType == ConfigurationType.BOOLEAN) {
            configValue = String.valueOf(isEnabled);
        }

        SystemConfiguration entity = SystemConfiguration.builder()
                .configKey(key)
                .displayName(formDto.getDisplayName() != null ? formDto.getDisplayName().trim() : key)
                .configValue(configValue)
                .configType(configType)
                .category(category)
                .description(formDto.getDescription())
                .enabled(isEnabled)
                .editable(true)
                .updatedBy(username != null ? username : "SYSTEM")
                .updatedAt(LocalDateTime.now())
                .build();

        SystemConfiguration saved = repository.save(entity);

        auditService.log(username != null ? username : "SYSTEM",
                "CONFIG_CREATE",
                "SystemConfiguration",
                saved.getId().toString(),
                "Created system configuration '" + saved.getConfigKey() + "' (" + saved.getDisplayName() + ") under " + saved.getCategory().name());

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public SystemConfigurationDto updateConfiguration(Long id, SystemConfigurationFormDto formDto, String username) {
        SystemConfiguration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Configuration not found with ID: " + id));

        if (!existing.isEditable()) {
            throw new BusinessException("System configuration '" + existing.getConfigKey() + "' is locked and cannot be edited.");
        }

        if (formDto.getDisplayName() != null && !formDto.getDisplayName().isBlank()) {
            existing.setDisplayName(formDto.getDisplayName().trim());
        }

        if (formDto.getCategory() != null && !formDto.getCategory().isBlank()) {
            existing.setCategory(ConfigurationCategory.fromString(formDto.getCategory()));
        }

        if (formDto.getConfigType() != null && !formDto.getConfigType().isBlank()) {
            existing.setConfigType(ConfigurationType.fromString(formDto.getConfigType()));
        }

        if (formDto.getDescription() != null) {
            existing.setDescription(formDto.getDescription().trim());
        }

        if (formDto.getEnabled() != null) {
            existing.setEnabled(formDto.getEnabled());
            if (existing.getConfigType() == ConfigurationType.BOOLEAN) {
                existing.setConfigValue(String.valueOf(formDto.getEnabled()));
            }
        }

        if (formDto.getConfigValue() != null && existing.getConfigType() != ConfigurationType.BOOLEAN) {
            existing.setConfigValue(formDto.getConfigValue().trim());
        }

        existing.setUpdatedBy(username != null ? username : "SYSTEM");
        existing.setUpdatedAt(LocalDateTime.now());

        SystemConfiguration saved = repository.save(existing);

        auditService.log(username != null ? username : "SYSTEM",
                "CONFIG_UPDATE",
                "SystemConfiguration",
                saved.getId().toString(),
                "Updated system configuration '" + saved.getConfigKey() + "' (" + saved.getDisplayName() + ")");

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public SystemConfigurationDto toggleStatus(Long id, String username) {
        SystemConfiguration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Configuration not found with ID: " + id));

        boolean newState = !existing.isEnabled();
        existing.setEnabled(newState);
        if (existing.getConfigType() == ConfigurationType.BOOLEAN) {
            existing.setConfigValue(String.valueOf(newState));
        }

        existing.setUpdatedBy(username != null ? username : "SYSTEM");
        existing.setUpdatedAt(LocalDateTime.now());

        SystemConfiguration saved = repository.save(existing);

        auditService.log(username != null ? username : "SYSTEM",
                "CONFIG_TOGGLE",
                "SystemConfiguration",
                saved.getId().toString(),
                (newState ? "Enabled" : "Disabled") + " system feature/configuration '" + saved.getConfigKey() + "'");

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public SystemConfigurationDto setFeatureStatus(String configKey, Boolean enabled, String username) {
        SystemConfiguration config = repository.findByConfigKey(configKey).orElseGet(() -> {
            String displayName = configKey;
            if ("FEATURE_OWN_ACCOUNT_PAYMENT_METHOD".equals(configKey)) displayName = "Own Account";
            else if ("FEATURE_IBFT_PAYMENT_METHOD".equals(configKey)) displayName = "IBFT";
            else if ("FEATURE_REMOTE_BRANCH".equals(configKey)) displayName = "Remote Branch";
            else if ("FEATURE_MDR_EDITABLE".equals(configKey)) displayName = "Custom MDR Rate Entry";
            else if ("FEATURE_MDR_ON_US_ACCOUNT_EDITABLE".equals(configKey)) displayName = "On-us (Acc.) Rate Custom Entry";
            else if ("FEATURE_MDR_ON_US_CREDIT_EDITABLE".equals(configKey)) displayName = "On-us (Credit) Rate Custom Entry";
            else if ("FEATURE_MDR_OTHER_ACCOUNT_EDITABLE".equals(configKey)) displayName = "Other (Acc.) Rate Custom Entry";
            else if ("FEATURE_MDR_OTHER_CREDIT_EDITABLE".equals(configKey)) displayName = "Other (Credit) Rate Custom Entry";

            boolean initVal = (enabled != null) ? enabled : true;
            return SystemConfiguration.builder()
                    .configKey(configKey)
                    .displayName(displayName)
                    .category(ConfigurationCategory.FEATURE_FLAG)
                    .configType(ConfigurationType.BOOLEAN)
                    .configValue(String.valueOf(initVal))
                    .enabled(initVal)
                    .editable(true)
                    .updatedBy(username != null ? username : "SYSTEM")
                    .updatedAt(LocalDateTime.now())
                    .build();
        });

        boolean newStatus = (enabled != null) ? enabled : !config.isEnabled();
        config.setEnabled(newStatus);
        config.setConfigValue(String.valueOf(newStatus));
        config.setUpdatedBy(username != null ? username : "SYSTEM");
        config.setUpdatedAt(LocalDateTime.now());

        SystemConfiguration saved = repository.save(config);

        // Condition 2: Enabling IBFT enables both IBFT and Remote Branch
        if ("FEATURE_IBFT_PAYMENT_METHOD".equals(configKey) && newStatus) {
            SystemConfiguration remoteBranch = repository.findByConfigKey("FEATURE_REMOTE_BRANCH").orElseGet(() ->
                    SystemConfiguration.builder()
                            .configKey("FEATURE_REMOTE_BRANCH")
                            .displayName("Remote Branch")
                            .category(ConfigurationCategory.FEATURE_FLAG)
                            .configType(ConfigurationType.BOOLEAN)
                            .configValue("true")
                            .enabled(true)
                            .editable(true)
                            .updatedBy(username != null ? username : "SYSTEM")
                            .updatedAt(LocalDateTime.now())
                            .build()
            );
            if (!remoteBranch.isEnabled()) {
                remoteBranch.setEnabled(true);
                remoteBranch.setConfigValue("true");
                remoteBranch.setUpdatedBy(username != null ? username : "SYSTEM");
                remoteBranch.setUpdatedAt(LocalDateTime.now());
                repository.save(remoteBranch);

                auditService.log(username != null ? username : "SYSTEM",
                        "CONFIG_TOGGLE",
                        "SystemConfiguration",
                        remoteBranch.getId() != null ? remoteBranch.getId().toString() : remoteBranch.getConfigKey(),
                        "Automatically enabled 'Remote Branch' because IBFT was enabled");
            }
        } else if ("FEATURE_REMOTE_BRANCH".equals(configKey) && !newStatus) {
            // Disabling Remote Branch also disables IBFT
            SystemConfiguration ibft = repository.findByConfigKey("FEATURE_IBFT_PAYMENT_METHOD").orElse(null);
            if (ibft != null && ibft.isEnabled()) {
                ibft.setEnabled(false);
                ibft.setConfigValue("false");
                ibft.setUpdatedBy(username != null ? username : "SYSTEM");
                ibft.setUpdatedAt(LocalDateTime.now());
                repository.save(ibft);

                auditService.log(username != null ? username : "SYSTEM",
                        "CONFIG_TOGGLE",
                        "SystemConfiguration",
                        ibft.getId() != null ? ibft.getId().toString() : ibft.getConfigKey(),
                        "Automatically disabled 'IBFT' because Remote Branch was disabled");
            }
        }

        auditService.log(username != null ? username : "SYSTEM",
                "CONFIG_TOGGLE",
                "SystemConfiguration",
                saved.getId() != null ? saved.getId().toString() : saved.getConfigKey(),
                (newStatus ? "Enabled" : "Disabled") + " system feature '" + saved.getConfigKey() + "' (" + saved.getDisplayName() + ")");

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public SystemConfigurationDto setConfigValue(String configKey, String value, String username) {
        SystemConfiguration config = repository.findByConfigKey(configKey).orElseGet(() ->
                SystemConfiguration.builder()
                        .configKey(configKey)
                        .displayName(configKey)
                        .category(ConfigurationCategory.SECURITY)
                        .configType(ConfigurationType.STRING)
                        .configValue(value)
                        .enabled(true)
                        .editable(true)
                        .updatedBy(username != null ? username : "SYSTEM")
                        .updatedAt(LocalDateTime.now())
                        .build()
        );

        config.setConfigValue(value != null ? value.trim() : "");
        config.setUpdatedBy(username != null ? username : "SYSTEM");
        config.setUpdatedAt(LocalDateTime.now());

        SystemConfiguration saved = repository.save(config);

        auditService.log(username != null ? username : "SYSTEM",
                "CONFIG_UPDATE",
                "SystemConfiguration",
                saved.getId() != null ? saved.getId().toString() : saved.getConfigKey(),
                "Updated configuration '" + saved.getConfigKey() + "' value to '" + value + "'");

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public void deleteConfiguration(Long id, String username) {
        SystemConfiguration existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Configuration not found with ID: " + id));

        if (!existing.isEditable()) {
            throw new BusinessException("Protected system configuration '" + existing.getConfigKey() + "' cannot be deleted.");
        }

        String key = existing.getConfigKey();
        String name = existing.getDisplayName();
        repository.delete(existing);

        auditService.log(username != null ? username : "SYSTEM",
                "CONFIG_DELETE",
                "SystemConfiguration",
                id.toString(),
                "Deleted custom configuration '" + key + "' (" + name + ")");
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getConfigurationMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        long total = repository.count();
        long enabled = repository.countByEnabledTrue();
        long disabled = repository.countByEnabledFalse();
        long featureFlags = repository.countByCategory(ConfigurationCategory.FEATURE_FLAG);

        metrics.put("total", total);
        metrics.put("enabled", enabled);
        metrics.put("disabled", disabled);
        metrics.put("featureFlags", featureFlags);
        return metrics;
    }

    @Override
    @Transactional(readOnly = true)
    public long getMaxFileSizeInBytes(String valueKey, String unitKey, long defaultValue, String defaultUnit) {
        String valStr = getConfigValue(valueKey, String.valueOf(defaultValue));
        String unitStr = getConfigValue(unitKey, defaultUnit);

        long val;
        try {
            val = Long.parseLong(valStr.trim());
            if (val <= 0) val = defaultValue;
        } catch (Exception e) {
            val = defaultValue;
        }

        if ("KB".equalsIgnoreCase(unitStr.trim())) {
            return val * 1024L;
        } else {
            // Default to MB
            return val * 1024L * 1024L;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getMaxFileSizeFormatted(String valueKey, String unitKey, String defaultValue, String defaultUnit) {
        String valStr = getConfigValue(valueKey, defaultValue);
        String unitStr = getConfigValue(unitKey, defaultUnit);
        String unit = "KB".equalsIgnoreCase(unitStr.trim()) ? "KB" : "MB";
        return valStr.trim() + " " + unit;
    }

    @Override
    @Transactional(readOnly = true)
    public long getAppFormMaxFileSizeBytes() {
        return getMaxFileSizeInBytes("FILE_MAX_SIZE_APPLICATION_FORM_VALUE", "FILE_MAX_SIZE_APPLICATION_FORM_UNIT", 1L, "MB");
    }

    @Override
    @Transactional(readOnly = true)
    public String getAppFormMaxFileSizeFormatted() {
        return getMaxFileSizeFormatted("FILE_MAX_SIZE_APPLICATION_FORM_VALUE", "FILE_MAX_SIZE_APPLICATION_FORM_UNIT", "1", "MB");
    }

    @Override
    @Transactional(readOnly = true)
    public long getQrMaxFileSizeBytes() {
        return getMaxFileSizeInBytes("FILE_MAX_SIZE_QR_CODE_VALUE", "FILE_MAX_SIZE_QR_CODE_UNIT", 1L, "MB");
    }

    @Override
    @Transactional(readOnly = true)
    public String getQrMaxFileSizeFormatted() {
        return getMaxFileSizeFormatted("FILE_MAX_SIZE_QR_CODE_VALUE", "FILE_MAX_SIZE_QR_CODE_UNIT", "1", "MB");
    }

    private SystemConfigurationDto mapToDto(SystemConfiguration c) {
        return SystemConfigurationDto.builder()
                .id(c.getId())
                .configKey(c.getConfigKey())
                .displayName(c.getDisplayName())
                .configValue(c.getConfigValue())
                .configType(c.getConfigType())
                .configTypeDisplayName(c.getConfigType() != null ? c.getConfigType().getDisplayName() : "")
                .category(c.getCategory())
                .categoryDisplayName(c.getCategory() != null ? c.getCategory().getDisplayName() : "")
                .categoryIcon(c.getCategory() != null ? c.getCategory().getIcon() : "bi-gear")
                .description(c.getDescription())
                .enabled(c.isEnabled())
                .editable(c.isEditable())
                .updatedBy(c.getUpdatedBy())
                .updatedAt(c.getUpdatedAt())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
