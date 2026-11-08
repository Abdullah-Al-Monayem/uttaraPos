package com.uttarabank.bqrmerchantacquisition.export.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItclConfigurationFormDto {
    private Long applicationId;
    private String applicationNo;
    private String status;

    // 1. Merchant Information
    @Builder.Default
    private String bankName = "Uttara Bank PLC";
    private String merchantName;
    private String merchantAddress;
    private String city;
    private String postalCode;
    private String telephoneMobile;
    private String email;
    private String ownerName;
    private String contactPersonName;
    private String contactPersonPhone;

    // 2. Terminal Information
    private String mid;
    private String tid;
    @Builder.Default
    private Integer numberOfTerminals = 1;
    private String mccCode;
    private String mdrPercent;

    @Builder.Default
    private boolean terminalTypeBdt = true;
    @Builder.Default
    private boolean terminalTypeUsd = false;

    private String paymentName;

    @Builder.Default
    private boolean paymentModeOwnAccount = true;
    @Builder.Default
    private boolean paymentModePayorder = false;
    @Builder.Default
    private boolean paymentModeEftn = false;

    // 9. Bank Details
    @Builder.Default
    private String settlementBankName = "Uttara Bank PLC";
    private String settlementPaymentName;
    private String settlementAccountNumber;
    private String settlementRoutingNumber;
    private String settlementBranchName;

    // 10. SIM Details
    @Builder.Default
    private boolean simGp = true;
    @Builder.Default
    private boolean simBlink = false;
    @Builder.Default
    private boolean simRobi = false;
    @Builder.Default
    private boolean simAirtel = false;
    @Builder.Default
    private boolean simTeletalk = false;

    @Builder.Default
    private String terminalBrand = "WIZAR";
    private String terminalSerialNo;

    // Page 2: Network Access & Capabilities
    @Builder.Default
    private boolean networkOnus = true;
    @Builder.Default
    private boolean networkQcash = true;
    @Builder.Default
    private boolean networkVisa = true;
    @Builder.Default
    private boolean networkMc = true;
    @Builder.Default
    private boolean networkNpsb = true;

    @Builder.Default
    private boolean capMagneticStripe = true;
    @Builder.Default
    private boolean capChipReader = true;
    @Builder.Default
    private boolean capContactless = true;

    @Builder.Default
    private boolean pinMandatory = false;
    @Builder.Default
    private boolean pinAndWithoutPin = true;

    private String deploymentDate;

    // Page 3: Bank Parameter Authorization
    private String checkerName;
    private String checkerDesignation;
    private String checkerDepartment;
    private String checkerDate;

    private String approverName;
    private String approverDesignation;
    private String approverDepartment;
    private String approverDate;
}

