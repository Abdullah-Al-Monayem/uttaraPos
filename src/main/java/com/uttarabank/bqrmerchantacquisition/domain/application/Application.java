package com.uttarabank.bqrmerchantacquisition.domain.application;

import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bqr_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_no", nullable = false, unique = true, length = 50)
    private String applicationNo;

    @Column(name = "agreement_date", nullable = false)
    private LocalDate agreementDate;

    // Branch & User Information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    // Business Information (Image 1)
    @Column(name = "merchant_name", nullable = false, length = 150)
    private String merchantName; // Legal Name

    @Column(name = "outlet_name", length = 150)
    private String outletName; // Commercial/Outlet Name

    @Column(name = "outlet_address", length = 300)
    private String outletAddress; // Outlet Address

    @Column(name = "contact_address", nullable = false, length = 300)
    private String contactAddress; // Preserved for compatibility

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private com.uttarabank.bqrmerchantacquisition.domain.location.District districtRef;

    @Column(name = "district", nullable = false, length = 100)
    private String district; // City

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "outlet_location", length = 20)
    @Builder.Default
    private String outletLocation = "Urban"; // Urban / Rural

    @Column(name = "trade_license_no", length = 50)
    private String tradeLicenseNo;

    @Column(name = "tin", length = 50)
    private String tin; // TIN/e-TIN

    @Column(name = "bin", length = 50)
    private String bin; // BIN

    @Column(name = "contact_no", nullable = false, length = 20)
    private String contactNo; // Phone/Mobile

    @Column(name = "sms_notification_mobile", length = 20)
    private String smsNotificationMobile;

    @Column(name = "email", length = 100)
    private String email;

    // Head Office Details
    @Column(name = "head_office_address", length = 300)
    private String headOfficeAddress;

    @Column(name = "company_address", nullable = false, length = 300)
    private String companyAddress; // Preserved for compatibility

    @Column(name = "head_office_phone", length = 20)
    private String headOfficePhone;

    @Column(name = "head_office_email", length = 100)
    private String headOfficeEmail;

    // Contact Person Details
    @Column(name = "contact_person_name", length = 150)
    private String contactPersonName;

    @Column(name = "contact_person_designation", length = 100)
    private String contactPersonDesignation;

    @Column(name = "contact_person_post_location", length = 150)
    private String contactPersonPostLocation;

    @Column(name = "contact_person_phone", length = 20)
    private String contactPersonPhone;

    @Column(name = "contact_person_email", length = 100)
    private String contactPersonEmail;

    // Business Details (Image 2)
    @Column(name = "business_type", nullable = false, length = 100)
    private String businessType; // Sole Proprietorship / Partnership / Limited Company / Other

    @Column(name = "merchant_type", length = 100)
    @Builder.Default
    private String merchantType = "Regular Merchant";

    @Column(name = "owner_name", nullable = false, length = 150)
    private String ownerName; // Name of Proprietor/Managing Director/Representative

    @Column(name = "proprietor_address", length = 300)
    private String proprietorAddress;

    @Column(name = "proprietor_nid", length = 30)
    private String proprietorNid;

    @Column(name = "proprietor_phone", length = 20)
    private String proprietorPhone;

    @Column(name = "proprietor_email", length = 100)
    private String proprietorEmail;

    @Column(name = "nature_of_business", length = 150)
    private String natureOfBusiness;

    @Column(name = "merchant_category_code", length = 20)
    private String merchantCategoryCode; // MCC

    @Column(name = "floor_area_sq_ft", length = 50)
    private String floorAreaSqFt;

    @Column(name = "space_ownership", length = 20)
    @Builder.Default
    private String spaceOwnership = "Owned"; // Owned / Rented

    @Column(name = "years_in_business")
    private Integer yearsInBusiness;

    @Column(name = "years_at_present_address")
    private Integer yearsAtPresentAddress;

    @Column(name = "monthly_turnover", precision = 18, scale = 2)
    private BigDecimal monthlyTurnover;

    @Column(name = "other_bank_pos", length = 10)
    @Builder.Default
    private String otherBankPos = "No"; // Yes / No

    // Required Documents Check Flags (Image 3)
    @Column(name = "has_trade_license_doc", nullable = false)
    @Builder.Default
    private boolean hasTradeLicenseDoc = false;

    @Column(name = "has_nid_doc", nullable = false)
    @Builder.Default
    private boolean hasNidDoc = false;

    @Column(name = "has_photo_doc", nullable = false)
    @Builder.Default
    private boolean hasPhotoDoc = false;

    @Column(name = "has_bank_proof_doc", nullable = false)
    @Builder.Default
    private boolean hasBankProofDoc = false;

    @Column(name = "has_tin_cert_doc", nullable = false)
    @Builder.Default
    private boolean hasTinCertDoc = false;

    @Column(name = "has_bin_doc", nullable = false)
    @Builder.Default
    private boolean hasBinDoc = false;

    @Column(name = "has_partnership_deed_doc", nullable = false)
    @Builder.Default
    private boolean hasPartnershipDeedDoc = false;

    @Column(name = "has_other_doc", nullable = false)
    @Builder.Default
    private boolean hasOtherDoc = false;

    // Attached Supporting Required Documents
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    @Builder.Default
    private List<ApplicationDocument> documents = new ArrayList<>();

    // Settlement Information (Image 3 & existing)
    @Column(name = "payment_method", nullable = false, length = 50)
    @Builder.Default
    private String paymentMethod = "Real-Time";

    @Column(name = "settlement_account", nullable = false, length = 30)
    private String settlementAccount;

    @Column(name = "account_name", nullable = false, length = 150)
    private String accountName;

    // IBFT Settlement Information
    @Column(name = "bank_name", length = 150)
    private String bankName;

    @Column(name = "bank_branch", length = 150)
    private String bankBranch;

    @Column(name = "routing_no", length = 20)
    private String routingNo;

    // Terminal Information (one merchant application -> many physical terminals)
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    @org.hibernate.annotations.BatchSize(size = 50)
    @Builder.Default
    private List<Terminal> terminals = new ArrayList<>();

    // MDR Configuration
    @Column(name = "on_us_mdr_account", nullable = false, precision = 18, scale = 4)
    private BigDecimal onUsMdrAccount;

    @Column(name = "on_us_mdr_credit", nullable = false, precision = 18, scale = 4)
    private BigDecimal onUsMdrCredit;

    @Column(name = "other_mdr_account", nullable = false, precision = 18, scale = 4)
    private BigDecimal otherMdrAccount;

    @Column(name = "other_mdr_credit", nullable = false, precision = 18, scale = 4)
    private BigDecimal otherMdrCredit;

    // Transaction Limit
    @Column(name = "daily_limit", nullable = false, precision = 18, scale = 2)
    private BigDecimal dailyLimit;

    @Column(name = "monthly_limit", nullable = false, precision = 18, scale = 2)
    private BigDecimal monthlyLimit;

    @Enumerated(EnumType.STRING)
    @Column(name = "fees_type", nullable = false, length = 20)
    @Builder.Default
    private FeesType feesType = FeesType.PERCENTAGE;

    // Workflow
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_sub_status", length = 50)
    private ProcessingSubStatus processingSubStatus;

    @Column(name = "processing_sub_status_at")
    private LocalDateTime processingSubStatusAt;

    @Column(name = "processing_sub_status_by", length = 100)
    private String processingSubStatusBy;

    @Column(name = "machine_received_from_itcl")
    private Boolean machineReceivedFromItcl;

    @Column(name = "machine_received_from_itcl_at")
    private LocalDateTime machineReceivedFromItclAt;

    @Column(name = "machine_received_from_itcl_by", length = 100)
    private String machineReceivedFromItclBy;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    // Audit Timestamps
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public MainApplicationStatus getMainStatus() {
        return MainApplicationStatus.resolve(this.status, this.processingSubStatus);
    }

    public ProcessingSubStatus getEffectiveProcessingSubStatus() {
        return ProcessingSubStatus.resolveEffective(this.status, this.processingSubStatus);
    }

    public boolean isMachineReceivedFromItclConfirmed() {
        return Boolean.TRUE.equals(this.machineReceivedFromItcl)
                || (this.machineReceivedFromItcl == null
                    && this.processingSubStatus == ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL);
    }

    public long getApprovedTerminalsCount() {
        if (terminals == null || terminals.isEmpty()) {
            return 0;
        }
        return terminals.stream().filter(t -> t.getStatus() == TerminalStatus.APPROVED).count();
    }

    public List<Terminal> getApprovedTerminals() {
        if (terminals == null || terminals.isEmpty()) {
            return List.of();
        }
        return terminals.stream().filter(t -> t.getStatus() == TerminalStatus.APPROVED).toList();
    }

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
