package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.MainApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationFilterDto {

    private String search;
    private Long branchId;
    private String zoneName;
    private String status;
    private String fromDate;
    private String toDate;
    private String month;
    private String date;
    private String sortOrder;

    public MainApplicationStatus resolveMainStatus() {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return MainApplicationStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public ApplicationStatus resolveLegacyStatus() {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ApplicationStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public boolean isLegacyPendingAuthorizationFilter() {
        return status != null && "PENDING_AUTHORIZATION".equalsIgnoreCase(status.trim());
    }
}
