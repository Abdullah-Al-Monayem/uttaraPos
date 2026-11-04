package com.uttarabank.bqrmerchantacquisition.posterminal.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosTerminalViewDto {
    private Long terminalId;
    private String terminalName;
    private String location;
    private String terminalMobileNo;
    private String mcc;

    private Long applicationId;
    private String applicationNo;
    private String merchantName;
    private String ownerName;
    private String contactNo;
    private String district;

    private Long branchId;
    private String branchName;
    private String branchCode;

    private TerminalStatus status;
    private boolean active;

    private String posModel;
    private String posSerialNumber;
    private String posBrand;
    private String posType;

    private String simNumber;
    private String simOperator;

    private LocalDateTime createdAt;
}

