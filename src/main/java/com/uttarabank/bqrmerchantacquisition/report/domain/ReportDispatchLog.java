package com.uttarabank.bqrmerchantacquisition.report.domain;

import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Tracks every generated PDF report so each one carries a stable,
// auto-incrementing official dispatch number (UBPLC/ICT/<year>/<3-digit seq>),
// shared across all report types and resetting to 001 on the next calendar year.
@Entity
@Table(name = "report_dispatch_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDispatchLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dispatch_year", nullable = false)
    private Integer dispatchYear;

    @Column(name = "sequence_no", nullable = false)
    private Integer sequenceNo;

    @Column(name = "dispatch_no", nullable = false, length = 50)
    private String dispatchNo;

    @Column(name = "report_type", nullable = false, length = 50)
    private String reportType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_by")
    private User generatedBy;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @PrePersist
    public void onCreate() {
        this.generatedAt = LocalDateTime.now();
    }
}
