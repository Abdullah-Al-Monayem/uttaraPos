package com.uttarabank.bqrmerchantacquisition.domain.requisition;

public enum RequisitionStatus {
    PENDING("Pending Review", "warning"),
    APPROVED("Approved", "success"),
    DISPATCHED("Dispatched", "primary"),
    DELIVERED("Delivered", "teal"),
    REJECTED("Rejected", "danger");

    private final String displayName;
    private final String badgeClass;

    RequisitionStatus(String displayName, String badgeClass) {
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

