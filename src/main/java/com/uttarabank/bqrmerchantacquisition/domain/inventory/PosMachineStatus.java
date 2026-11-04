package com.uttarabank.bqrmerchantacquisition.domain.inventory;

public enum PosMachineStatus {
    IN_STOCK("In Stock", "success"),
    ALLOCATED("Allocated", "primary"),
    FAULTY("Faulty", "danger"),
    UNDER_MAINTENANCE("Under Maintenance", "warning"),
    RETIRED("Retired", "secondary");

    private final String displayName;
    private final String badgeClass;

    PosMachineStatus(String displayName, String badgeClass) {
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

