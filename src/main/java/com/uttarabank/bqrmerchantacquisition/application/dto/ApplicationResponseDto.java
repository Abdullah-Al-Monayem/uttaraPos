package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.FeesType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponseDto {

    private Long id;
    private String applicationNo;
    private LocalDate agreementDate;

    // Branch & User
    private Long branchId;
    private String branchName;
    private String branchCode;
    private String createdByFullName;
    private String updatedByFullName;
    private String authorizedByFullName;
    private String approvedByFullName;

    // 1. Business Information
    private String merchantName; // Legal Name
    private String outletName; // Commercial/Outlet Name
    private String outletAddress;
    private String contactAddress;
    private String district;
    private String postalCode;
    private String outletLocation;
    private String tradeLicenseNo;
    private String tin;
    private String bin;
    private String contactNo;
    private String smsNotificationMobile;
    private String email;

    // Head Office Details
    private String headOfficeAddress;
    private String companyAddress;
    private String headOfficePhone;
    private String headOfficeEmail;

    // Contact Person Details
    private String contactPersonName;
    private String contactPersonDesignation;
    private String contactPersonPostLocation;
    private String contactPersonPhone;
    private String contactPersonEmail;

    // 2. Business Details
    private String businessType;
    private String merchantType;
    private String ownerName;
    private String proprietorAddress;
    private String proprietorNid;
    private String proprietorPhone;
    private String proprietorEmail;
    private String natureOfBusiness;
    private String merchantCategoryCode;
    private String floorAreaSqFt;
    private String spaceOwnership;
    private Integer yearsInBusiness;
    private Integer yearsAtPresentAddress;
    private BigDecimal monthlyTurnover;
    private String otherBankPos;

    // 3. Required Documents Flags & Uploaded Details
    private boolean hasTradeLicenseDoc;
    private boolean hasNidDoc;
    private boolean hasPhotoDoc;
    private boolean hasBankProofDoc;
    private boolean hasTinCertDoc;
    private boolean hasBinDoc;
    private boolean hasPartnershipDeedDoc;
    private boolean hasOtherDoc;
    private Map<String, String> uploadedDocuments; // docType -> fileName

    // 4. Settlement Information
    private String paymentMethod;
    private String settlementAccount;
    private String accountName;
    private String bankName;
    private String bankBranch;
    private String routingNo;

    // 5. Terminal Information (one merchant application -> many terminals)
    private List<TerminalResponseDto> terminals;

    // 6. MDR Configuration
    private BigDecimal onUsMdrAccount;
    private BigDecimal onUsMdrCredit;
    private BigDecimal otherMdrAccount;
    private BigDecimal otherMdrCredit;

    // 7. Transaction Limit
    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
    private FeesType feesType;

    // 8. Workflow & Audit
    private ApplicationStatus status;
    private String remarks;
    private String rejectionReason;
    private String applicationFormFileName;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public long getPendingTerminalsCount() {
        if (terminals == null || terminals.isEmpty()) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.PENDING_APPROVAL
                          || t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.AUTHORIZED_BY_BRANCH)
                .count();
    }

    public long getActiveTerminalsCount() {
        if (terminals == null || terminals.isEmpty()) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.getStatus() != com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.PENDING_APPROVAL
                          && t.getStatus() != com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.AUTHORIZED_BY_BRANCH
                          && t.getStatus() != com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.REJECTED)
                .count();
    }

    public long getRejectedTerminalsCount() {
        if (terminals == null) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.REJECTED)
                .count();
    }

    public boolean isHasRejectedTerminals() {
        return getRejectedTerminalsCount() > 0;
    }

    public String getRejectedTerminalBadgeText() {
        long rejected = getRejectedTerminalsCount();
        if (rejected <= 0) {
            return null;
        }
        return rejected + " Terminal" + (rejected > 1 ? "s" : "") + " Rejected";
    }

    public long getQrReadyTerminalsCount() {
        if (terminals == null || terminals.isEmpty()) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.isQrAvailable()
                          || t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.QR_CODE_UPLOADED
                          || t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.QR_CODE_DOWNLOADED)
                .count();
    }

    public boolean isHasQrReadyTerminals() {
        return getQrReadyTerminalsCount() > 0;
    }

    public boolean isHasPartialQrReady() {
        long ready = getQrReadyTerminalsCount();
        long total = (terminals != null) ? terminals.size() : 0;
        return ready > 0 && (ready < total || (status != ApplicationStatus.QR_CODE_UPLOADED && status != ApplicationStatus.QR_CODE_DOWNLOADED));
    }

    public String getQrReadyBadgeText() {
        long ready = getQrReadyTerminalsCount();
        long total = (terminals != null) ? terminals.size() : 0;
        if (ready <= 0) {
            return null;
        }
        if (total > 1) {
            return "Ready: " + ready + "/" + total;
        }
        return "Ready";
    }
}
