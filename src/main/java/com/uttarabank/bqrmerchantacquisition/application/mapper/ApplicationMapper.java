package com.uttarabank.bqrmerchantacquisition.application.mapper;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalResponseDto;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ApplicationMapper {

    public TerminalResponseDto toTerminalResponseDto(Terminal terminal) {
        boolean qrAvailable = terminal.isQrAvailable();
        return TerminalResponseDto.builder()
                .id(terminal.getId())
                .terminalName(terminal.getTerminalName())
                .location(terminal.getLocation())
                .terminalMobileNo(terminal.getTerminalMobileNo())
                .mcc(terminal.getMcc())
                .status(terminal.getStatus())
                .qrAvailable(qrAvailable)
                .qrFileName(null)
                .rejectionReason(terminal.getRejectionReason())
                .build();
    }

    public TerminalFormDto toTerminalFormDto(Terminal terminal) {
        return TerminalFormDto.builder()
                .id(terminal.getId())
                .terminalName(terminal.getTerminalName())
                .location(terminal.getLocation())
                .terminalMobileNo(terminal.getTerminalMobileNo())
                .mcc(terminal.getMcc())
                .build();
    }

    public ApplicationResponseDto toResponseDto(Application entity) {
        if (entity == null) {
            return null;
        }

        List<TerminalResponseDto> terminals = entity.getTerminals() == null ? List.of() :
                entity.getTerminals().stream().map(this::toTerminalResponseDto).collect(Collectors.toList());

        return ApplicationResponseDto.builder()
                .id(entity.getId())
                .applicationNo(entity.getApplicationNo())
                .agreementDate(entity.getAgreementDate())
                .branchId(entity.getBranch() != null ? entity.getBranch().getId() : null)
                .branchCode(entity.getBranch() != null ? entity.getBranch().getBranchCode() : "N/A")
                .branchName(entity.getBranch() != null ? entity.getBranch().getBranchName() : "N/A")
                .createdByFullName(entity.getCreatedBy() != null ? entity.getCreatedBy().getFullName() : "")
                .updatedByFullName(entity.getUpdatedBy() != null ? entity.getUpdatedBy().getFullName() : "")
                .merchantName(entity.getMerchantName())
                .ownerName(entity.getOwnerName())
                .businessType(entity.getBusinessType())
                .merchantType(entity.getMerchantType())
                .contactNo(entity.getContactNo())
                .email(entity.getEmail())
                .companyAddress(entity.getCompanyAddress())
                .contactAddress(entity.getContactAddress())
                .district(entity.getDistrict())
                .postalCode(entity.getPostalCode())
                .paymentMethod(entity.getPaymentMethod())
                .settlementAccount(entity.getSettlementAccount())
                .accountName(entity.getAccountName())
                .bankName(entity.getBankName())
                .bankBranch(entity.getBankBranch())
                .routingNo(entity.getRoutingNo())
                .terminals(terminals)
                .onUsMdrAccount(formatMdr(entity.getOnUsMdrAccount()))
                .onUsMdrCredit(formatMdr(entity.getOnUsMdrCredit()))
                .otherMdrAccount(formatMdr(entity.getOtherMdrAccount()))
                .otherMdrCredit(formatMdr(entity.getOtherMdrCredit()))
                .dailyLimit(entity.getDailyLimit())
                .monthlyLimit(entity.getMonthlyLimit())
                .feesType(entity.getFeesType())
                .status(entity.getStatus())
                .remarks(entity.getRemarks())
                .rejectionReason(entity.getRejectionReason())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public ApplicationFormDto toFormDto(Application entity) {
        if (entity == null) {
            return null;
        }

        List<TerminalFormDto> terminals = entity.getTerminals() == null ? List.of() :
                entity.getTerminals().stream().map(this::toTerminalFormDto).collect(Collectors.toList());

        return ApplicationFormDto.builder()
                .id(entity.getId())
                .applicationNo(entity.getApplicationNo())
                .agreementDate(entity.getAgreementDate())
                .branchId(entity.getBranch() != null ? entity.getBranch().getId() : null)
                .merchantName(entity.getMerchantName())
                .ownerName(entity.getOwnerName())
                .businessType(entity.getBusinessType())
                .merchantType(entity.getMerchantType())
                .contactNo(entity.getContactNo())
                .email(entity.getEmail())
                .companyAddress(entity.getCompanyAddress())
                .contactAddress(entity.getContactAddress())
                .districtId(entity.getDistrictRef() != null ? entity.getDistrictRef().getId() : null)
                .district(entity.getDistrict())
                .postalCode(entity.getPostalCode())
                .paymentMethod(entity.getPaymentMethod())
                .settlementAccount(entity.getSettlementAccount())
                .accountName(entity.getAccountName())
                .bankName(entity.getBankName())
                .bankBranch(entity.getBankBranch())
                .routingNo(entity.getRoutingNo())
                .terminals(terminals)
                .onUsMdrAccount(formatMdr(entity.getOnUsMdrAccount()))
                .onUsMdrCredit(formatMdr(entity.getOnUsMdrCredit()))
                .otherMdrAccount(formatMdr(entity.getOtherMdrAccount()))
                .otherMdrCredit(formatMdr(entity.getOtherMdrCredit()))
                .dailyLimit(formatLimit(entity.getDailyLimit()))
                .monthlyLimit(formatLimit(entity.getMonthlyLimit()))
                .feesType(entity.getFeesType())
                .status(entity.getStatus())
                .remarks(entity.getRemarks())
                .build();
    }

    private java.math.BigDecimal formatLimit(java.math.BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(0, java.math.RoundingMode.HALF_UP);
    }

    private java.math.BigDecimal formatMdr(java.math.BigDecimal value) {
        if (value == null) {
            return new java.math.BigDecimal("0.00");
        }
        return value.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
