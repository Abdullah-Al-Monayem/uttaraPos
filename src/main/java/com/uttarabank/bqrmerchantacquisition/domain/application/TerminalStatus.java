package com.uttarabank.bqrmerchantacquisition.domain.application;

// Declared in pipeline order: natural enum ordering doubles as the progress
// ordinal used to derive Application.status from its terminals (see
// ApplicationWorkflowService.recomputeApplicationStatus).
public enum TerminalStatus {
    PENDING_APPROVAL("Pending Authorize", "indigo"),
    AUTHORIZED_BY_BRANCH("Authorized", "cyan"),
    APPROVED("Approved", "success"),
    SENT_TO_VENDOR("Processing", "teal"),
    DISPATCHED("In Transit to Branch", "info"),
    RECEIVED_BY_BRANCH("Received at Branch", "teal"),
    ACKNOWLEDGMENT_UPLOADED("Ack Uploaded", "orange"),
    QR_CODE_UPLOADED("Configured", "orange"),
    QR_CODE_DOWNLOADED("Delivered & Active", "success"),
    REJECTED("Rejected", "danger");

    private final String displayName;
    private final String badgeClass;

    TerminalStatus(String displayName, String badgeClass) {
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
