package com.uttarabank.bqrmerchantacquisition.export.domain;

import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "itcl_export_batches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItclExportBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "export_date", nullable = false)
    private LocalDate exportDate;

    @Column(name = "sequence_no", nullable = false)
    private Integer sequenceNo;

    @Column(name = "file_id", nullable = false, length = 20)
    private String fileId;

    @Column(name = "total_applications", nullable = false)
    @Builder.Default
    private Integer totalApplications = 0;

    @Column(name = "total_terminals", nullable = false)
    @Builder.Default
    private Integer totalTerminals = 0;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "PROCESSING";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "batch", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @org.hibernate.annotations.BatchSize(size = 50)
    @Builder.Default
    private List<ItclExportBatchItem> items = new ArrayList<>();

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public String getDerivedStatusDisplayName() {
        try {
            if (items == null || items.isEmpty()) {
                return this.status != null ? this.status : "Processing";
            }
            boolean anyTerminal = false;
            boolean allDownloaded = true;
            boolean allUploadedOrDownloaded = true;
            boolean anyUploadedOrDownloaded = false;

            for (ItclExportBatchItem item : items) {
                Application app = item.getApplication();
                if (app != null && app.getTerminals() != null && !app.getTerminals().isEmpty()) {
                    for (Terminal t : app.getTerminals()) {
                        anyTerminal = true;
                        TerminalStatus ts = t.getStatus();
                        if (ts != TerminalStatus.QR_CODE_DOWNLOADED) {
                            allDownloaded = false;
                        }
                        if (ts != TerminalStatus.QR_CODE_UPLOADED && ts != TerminalStatus.QR_CODE_DOWNLOADED) {
                            allUploadedOrDownloaded = false;
                        } else {
                            anyUploadedOrDownloaded = true;
                        }
                    }
                }
            }

            if (!anyTerminal) {
                return this.status != null ? this.status : "Processing";
            }
            if (allDownloaded) {
                return "Delivered";
            }
            if (allUploadedOrDownloaded) {
                return "QR Uploaded";
            }
            if (anyUploadedOrDownloaded) {
                return "Partially Uploaded";
            }
            return this.status != null ? this.status : "Processing";
        } catch (Exception e) {
            return this.status != null ? this.status : "Processing";
        }
    }

    public String getDerivedStatusBadgeClass() {
        String derived = getDerivedStatusDisplayName();
        return switch (derived) {
            case "Delivered" -> "success";
            case "QR Uploaded" -> "orange";
            case "Partially Uploaded" -> "azure";
            default -> "teal";
        };
    }

    public String getDerivedStatusIcon() {
        String derived = getDerivedStatusDisplayName();
        return switch (derived) {
            case "Delivered" -> "bi bi-check-circle-fill";
            case "QR Uploaded" -> "bi bi-qr-code";
            case "Partially Uploaded" -> "bi bi-pie-chart-fill";
            default -> "bi bi-gear-wide-connected";
        };
    }
}
