package com.uttarabank.bqrmerchantacquisition.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CdAdminReportRow {

    private String employeeId;
    private String fullName;
    private long approvedAllTime;
    private long approvedThisMonth;
    private long rejectedAllTime;
    private long rejectedThisMonth;
    private long qrUploadedAllTime;
    private long qrUploadedThisMonth;

    public long getTotalActionsAllTime() {
        return approvedAllTime + rejectedAllTime + qrUploadedAllTime;
    }
}
