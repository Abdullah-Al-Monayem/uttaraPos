package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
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
    private ApplicationStatus status;
    private String fromDate;
    private String toDate;
    private String month;
    private String date;
    private String sortOrder;
}
