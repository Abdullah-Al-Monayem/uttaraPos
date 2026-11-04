package com.uttarabank.bqrmerchantacquisition.system.domain;

public enum ConfigurationCategory {
    FEATURE_FLAG("Feature Flags", "bi-toggle-on", "Enable or disable optional system capabilities and modules"),
    APPLICATION("Application Settings", "bi-app-indicator", "General POS application limits and operational parameters"),
    FILE_UPLOAD("File Uploads", "bi-cloud-arrow-up", "Document, image, and PDF attachment upload limits and parameters"),
    SECURITY("Security & Access", "bi-shield-check", "Session, password, authentication, and audit trail controls"),
    NOTIFICATION("Notifications", "bi-bell", "SMS, email, and automated alert dispatch settings"),
    SYSTEM("System & Integration", "bi-hdd-network", "Host systems, batch job timings, and API integration settings");

    private final String displayName;
    private final String icon;
    private final String description;

    ConfigurationCategory(String displayName, String icon, String description) {
        this.displayName = displayName;
        this.icon = icon;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public String getDescription() {
        return description;
    }

    public static ConfigurationCategory fromString(String category) {
        if (category == null || category.isBlank()) {
            return FEATURE_FLAG;
        }
        try {
            return ConfigurationCategory.valueOf(category.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return FEATURE_FLAG;
        }
    }
}
