package com.uttarabank.bqrmerchantacquisition.domain.inventory;

public enum SimCardStatus {
    IN_STOCK("In Stock", "success"),
    ALLOCATED("Allocated", "primary"),
    SUSPENDED("Suspended", "warning"),
    DEACTIVATED("Deactivated", "secondary");

    private final String displayName;
    private final String badgeClass;

    SimCardStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}

