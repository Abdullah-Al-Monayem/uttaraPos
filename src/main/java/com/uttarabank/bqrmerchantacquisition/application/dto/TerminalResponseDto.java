package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerminalResponseDto {

    private Long id;
    private String terminalName;
    private String location;
    private String terminalMobileNo;
    private String mcc;
    private TerminalStatus status;
    private boolean qrAvailable;
    private String qrFileName;
    private String rejectionReason;

    private Long posMachineId;
    private String posSerialNumber;
    private String posModel;
    private String posBrand;
    private String simNumber;
    private String simOperator;

    private java.time.LocalDateTime dispatchedAt;
    private String dispatchedBy;
    private java.time.LocalDateTime branchReceivedAt;
    private String branchReceivedBy;
    private String acknowledgmentFilePath;
    private java.time.LocalDateTime acknowledgmentUploadedAt;
    private String acknowledgmentUploadedBy;
    private java.time.LocalDateTime activatedAt;
    private String activatedBy;
    private boolean active;
}
