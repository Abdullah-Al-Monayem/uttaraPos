package com.uttarabank.bqrmerchantacquisition.export.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class BatchSummaryDto {
    private Long id;
    private String fileId;
    private LocalDate exportDate;
    private Integer totalApplications;
    private Integer totalTerminals;
    private String createdBy;
    private LocalDateTime createdAt;
    private String derivedStatusDisplayName;

    public BatchSummaryDto(Long id, String fileId, LocalDate exportDate, Integer totalApplications, Integer totalTerminals, String createdBy, LocalDateTime createdAt, String derivedStatusDisplayName) {
        this.id = id;
        this.fileId = fileId;
        this.exportDate = exportDate;
        this.totalApplications = totalApplications;
        this.totalTerminals = totalTerminals;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.derivedStatusDisplayName = derivedStatusDisplayName;
    }

    public Long getId() { return id; }
    public String getFileId() { return fileId; }
    public LocalDate getExportDate() { return exportDate; }
    public Integer getTotalApplications() { return totalApplications; }
    public Integer getTotalTerminals() { return totalTerminals; }
    public String getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getDerivedStatusDisplayName() { return derivedStatusDisplayName; }

    public String getDerivedStatusBadgeClass() {
        return switch (derivedStatusDisplayName) {
            case "Delivered" -> "success";
            case "QR Uploaded" -> "orange";
            case "Partially Uploaded" -> "azure";
            default -> "teal";
        };
    }

    public String getDerivedStatusIcon() {
        return switch (derivedStatusDisplayName) {
            case "Delivered" -> "bi bi-check-circle-fill";
            case "QR Uploaded" -> "bi bi-qr-code";
            case "Partially Uploaded" -> "bi bi-pie-chart-fill";
            default -> "bi bi-gear-wide-connected";
        };
    }
}
