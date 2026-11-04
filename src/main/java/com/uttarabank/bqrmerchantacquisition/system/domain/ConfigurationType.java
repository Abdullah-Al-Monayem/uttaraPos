package com.uttarabank.bqrmerchantacquisition.system.domain;

public enum ConfigurationType {
    BOOLEAN("Boolean Switch (On/Off)"),
    STRING("Text String"),
    NUMBER("Numeric Value"),
    JSON("JSON / Structured");

    private final String displayName;

    ConfigurationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ConfigurationType fromString(String type) {
        if (type == null || type.isBlank()) {
            return BOOLEAN;
        }
        try {
            return ConfigurationType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return STRING;
        }
    }
}
