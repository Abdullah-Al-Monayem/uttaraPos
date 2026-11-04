package com.uttarabank.bqrmerchantacquisition.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchMonthlyReportRow {

    private String branchCode;
    private String branchName;
    private long submitted;
    private long approved;
    private long rejected;
    private long pending;
    private long totalTerminals;
    private long qrDownloaded;

    public double getApprovalRate() {
        long totalDecided = approved + rejected;
        if (totalDecided > 0) {
            return Math.round(((double) approved / totalDecided * 100.0) * 10.0) / 10.0;
        } else if (submitted > 0) {
            return Math.round(((double) approved / submitted * 100.0) * 10.0) / 10.0;
        }
        return 0.0;
    }
}
