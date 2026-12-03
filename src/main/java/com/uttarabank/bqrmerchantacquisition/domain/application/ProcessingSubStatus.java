package com.uttarabank.bqrmerchantacquisition.domain.application;

public enum ProcessingSubStatus {
    ITCL_FORM_GENERATED(
            1,
            "ITCL Form Generated",
            "ITCL merchant & POS configuration form PDF has been generated.",
            "bi-file-earmark-pdf"
    ),
    REQUEST_SENT_TO_ITCL(
            2,
            "Request Sent to ITCL",
            "Request batch has been exported and sent to ITCL for procurement/configuration.",
            "bi-send-check"
    ),
    MACHINE_RECEIVED_FROM_ITCL(
            3,
            "Machine Received from ITCL",
            "Configured POS machine has been received at Head Office from ITCL.",
            "bi-box-arrow-in-down"
    ),
    FORWARDING_LETTER_GENERATED(
            4,
            "Forwarding Letter Generated",
            "Branch delivery forwarding / acknowledgement letter has been generated.",
            "bi-file-earmark-text"
    ),
    MACHINE_DISPATCHED_TO_BRANCH(
            5,
            "Machine Dispatched to Branch",
            "POS hardware has been allocated and dispatched to the acquiring branch.",
            "bi-truck"
    ),
    AWAITING_BRANCH_ACKNOWLEDGEMENT(
            6,
            "Awaiting Acknowledgement from Branch",
            "POS machine received at branch; awaiting signed merchant acknowledgement letter upload.",
            "bi-clipboard-check"
    );

    private final int stepNumber;
    private final String displayName;
    private final String description;
    private final String iconClass;

    ProcessingSubStatus(int stepNumber, String displayName, String description, String iconClass) {
        this.stepNumber = stepNumber;
        this.displayName = displayName;
        this.description = description;
        this.iconClass = iconClass;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getIconClass() {
        return iconClass;
    }

    public boolean isBefore(ProcessingSubStatus other) {
        return other != null && this.stepNumber < other.stepNumber;
    }

    public boolean isAtLeast(ProcessingSubStatus other) {
        return other == null || this.stepNumber >= other.stepNumber;
    }

    public static ProcessingSubStatus max(ProcessingSubStatus a, ProcessingSubStatus b) {
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        return a.stepNumber >= b.stepNumber ? a : b;
    }

    public static ProcessingSubStatus resolveEffective(ApplicationStatus appStatus, ProcessingSubStatus recorded) {
        ProcessingSubStatus implied = impliedFromStatus(appStatus);
        return max(recorded, implied);
    }

    public static ProcessingSubStatus impliedFromStatus(ApplicationStatus appStatus) {
        if (appStatus == null) {
            return null;
        }
        return switch (appStatus) {
            case SENT_TO_VENDOR -> REQUEST_SENT_TO_ITCL;
            case DISPATCHED -> MACHINE_DISPATCHED_TO_BRANCH;
            case RECEIVED_BY_BRANCH, QR_CODE_UPLOADED, ACKNOWLEDGMENT_UPLOADED, QR_CODE_DOWNLOADED ->
                    AWAITING_BRANCH_ACKNOWLEDGEMENT;
            default -> null;
        };
    }
}
