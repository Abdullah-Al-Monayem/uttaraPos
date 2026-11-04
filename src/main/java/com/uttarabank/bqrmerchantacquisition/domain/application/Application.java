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

    // Merchant Information
    @Column(name = "merchant_name", nullable = false, length = 150)
    private String merchantName;

    @Column(name = "owner_name", nullable = false, length = 150)
    private String ownerName;

    @Column(name = "business_type", nullable = false, length = 100)
    private String businessType;

    @Column(name = "merchant_type", nullable = false, length = 100)
    private String merchantType;

    @Column(name = "contact_no", nullable = false, length = 20)
    private String contactNo;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "company_address", nullable = false, length = 300)
    private String companyAddress;

    @Column(name = "contact_address", nullable = false, length = 300)
    private String contactAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private com.uttarabank.bqrmerchantacquisition.domain.location.District districtRef;

    @Column(name = "district", nullable = false, length = 100)
    private String district;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    // Settlement Information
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

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    // Audit Timestamps
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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
