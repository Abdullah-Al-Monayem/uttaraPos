package com.uttarabank.bqrmerchantacquisition.domain.application;

public enum ApplicationStatus {
    DRAFT("Draft", "secondary"),
    SUBMITTED("Submitted", "indigo"),
    AUTHORIZED_BY_BRANCH("Authorized", "cyan"),
    APPROVED("Approved", "success"),
    REJECTED("Rejected", "danger"),
    SENT_TO_VENDOR("Processing", "teal"),
    DISPATCHED("In Transit to Branch", "info"),
    RECEIVED_BY_BRANCH("Received at Branch", "teal"),
    ACKNOWLEDGMENT_UPLOADED("Ack Uploaded", "orange"),
    QR_CODE_UPLOADED("Configured", "orange"),
    QR_CODE_DOWNLOADED("Delivered", "success");

    private final String displayName;
    private final String badgeClass;

    ApplicationStatus(String displayName, String badgeClass) {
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
