package com.uttarabank.bqrmerchantacquisition.domain.application;

public enum MainApplicationStatus {
    DRAFT(
            "Draft",
            "Application has been saved as a draft and can still be edited by the Maker.",
            "Maker",
            "bi-pencil-square"
    ),
    PENDING_BRANCH_AUTHORIZATION(
            "Branch Authorization",
            "Application has been submitted by Maker and is awaiting Branch Checker review and authorization.",
            "Branch Checker",
            "bi-shield-check"
    ),
    PENDING_ADMIN_AUTHORIZATION(
            "POS Admin Authorization",
            "Application has been authorized by Branch Checker and is awaiting POS Admin approval.",
            "POS Admin",
            "bi-hourglass-split"
    ),
    APPROVED(
            "Approved",
            "Application has been approved by POS Admin (HO) and is eligible for further processing.",
            "POS Admin",
            "bi-check-circle-fill"
    ),
    DECLINED(
            "Declined",
            "Application has been declined/returned to Maker. Maker can edit and resubmit it.",
            "Maker",
            "bi-x-circle-fill"
    ),
    PROCESSING(
            "Processing",
            "Approved application is under processing (ITCL form, ITCL procurement, dispatch & branch receipt).",
            "POS Team / ITCL",
            "bi-gear-wide-connected"
    ),
    COMPLETED(
            "Completed",
            "Branch has received the POS machine and uploaded the signed acknowledgement letter.",
            "Branch",
            "bi-check2-all"
    );

    private final String displayName;
    private final String description;
    private final String actionBy;
    private final String iconClass;

    MainApplicationStatus(String displayName, String description, String actionBy, String iconClass) {
        this.displayName = displayName;
        this.description = description;
        this.actionBy = actionBy;
        this.iconClass = iconClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getActionBy() {
        return actionBy;
    }

    public String getIconClass() {
        return iconClass;
    }

    public static MainApplicationStatus resolve(ApplicationStatus status, ProcessingSubStatus processingSubStatus) {
        if (status == null || status == ApplicationStatus.DRAFT) {
            return DRAFT;
        }
        return switch (status) {
            case SUBMITTED -> PENDING_BRANCH_AUTHORIZATION;
            case AUTHORIZED_BY_BRANCH -> PENDING_ADMIN_AUTHORIZATION;
            case REJECTED -> DECLINED;
            case APPROVED -> processingSubStatus != null ? PROCESSING : APPROVED;
            case SENT_TO_VENDOR, DISPATCHED, RECEIVED_BY_BRANCH, QR_CODE_UPLOADED -> PROCESSING;
            case ACKNOWLEDGMENT_UPLOADED, QR_CODE_DOWNLOADED -> COMPLETED;
            default -> DRAFT;
        };
    }

    public static String resolveSubStatusLabel(ApplicationStatus status, ProcessingSubStatus processingSubStatus) {
        if (status == null || status == ApplicationStatus.DRAFT) {
            return "Saved as Draft";
        }
        return switch (status) {
            case SUBMITTED -> "Awaiting Branch Checker";
            case AUTHORIZED_BY_BRANCH -> "Authorized by Branch · Awaiting POS Admin";
            case APPROVED -> {
                ProcessingSubStatus eff = ProcessingSubStatus.resolveEffective(status, processingSubStatus);
                yield eff != null ? "Step " + eff.getStepNumber() + "/6 · " + eff.getDisplayName() : "Eligible for Processing";
            }
            case SENT_TO_VENDOR, DISPATCHED, RECEIVED_BY_BRANCH, QR_CODE_UPLOADED -> {
                ProcessingSubStatus eff = ProcessingSubStatus.resolveEffective(status, processingSubStatus);
                yield eff != null ? "Step " + eff.getStepNumber() + "/6 · " + eff.getDisplayName() : "Under Processing";
            }
            case ACKNOWLEDGMENT_UPLOADED -> "Signed Acknowledgement Uploaded · Pending Activation";
            case QR_CODE_DOWNLOADED -> "Signed Acknowledgement Verified · Active";
            case REJECTED -> "Returned to Maker · Edit & Resubmit";
            default -> status.getDisplayName();
        };
    }
}
