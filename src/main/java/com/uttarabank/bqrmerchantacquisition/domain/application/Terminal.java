package com.uttarabank.bqrmerchantacquisition.domain.application;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "terminals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Terminal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Column(name = "terminal_name", nullable = false, length = 150)
    private String terminalName;

    @Column(name = "location", nullable = false, length = 200)
    private String location;

    @Column(name = "terminal_mobile_no", length = 20)
    private String terminalMobileNo;

    @Column(name = "mcc", nullable = false, length = 10)
    private String mcc;

    @Enumerated(EnumType.STRING)
    @Column(name = "terminal_status", nullable = false, length = 30)
    @Builder.Default
    private TerminalStatus status = TerminalStatus.PENDING_APPROVAL;



    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @OneToOne(mappedBy = "allocatedTerminal", fetch = FetchType.LAZY)
    private com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine posMachine;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "dispatched_at")
    private LocalDateTime dispatchedAt;

    @Column(name = "dispatched_by", length = 100)
    private String dispatchedBy;

    @Column(name = "branch_received_at")
    private LocalDateTime branchReceivedAt;

    @Column(name = "branch_received_by", length = 100)
    private String branchReceivedBy;

    @Column(name = "acknowledgment_file_path", length = 500)
    private String acknowledgmentFilePath;

    @Column(name = "acknowledgment_uploaded_at")
    private LocalDateTime acknowledgmentUploadedAt;

    @Column(name = "acknowledgment_uploaded_by", length = 100)
    private String acknowledgmentUploadedBy;

    @Column(name = "activated_at")
    private LocalDateTime activatedAt;

    @Column(name = "activated_by", length = 100)
    private String activatedBy;

    public void setTerminalName(String terminalName) {
        this.terminalName = terminalName != null ? terminalName.trim().toUpperCase() : null;
    }

    public void setLocation(String location) {
        this.location = location != null ? location.trim().toUpperCase() : null;
    }

    @PrePersist
    @jakarta.persistence.PreUpdate
    public void onSave() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.terminalName != null) {
            this.terminalName = this.terminalName.trim().toUpperCase();
        }
        if (this.location != null) {
            this.location = this.location.trim().toUpperCase();
        }
    }

    public boolean isQrAvailable() {
        return status == TerminalStatus.QR_CODE_UPLOADED || status == TerminalStatus.QR_CODE_DOWNLOADED;
    }

    public String getTid() {
        return this.terminalName;
    }
}
