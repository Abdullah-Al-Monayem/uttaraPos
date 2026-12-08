package com.uttarabank.bqrmerchantacquisition.application.mapper;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalResponseDto;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ApplicationMapper {

    public TerminalResponseDto toTerminalResponseDto(Terminal terminal) {
        boolean qrAvailable = terminal.isQrAvailable();
        Long posMachineId = null;
        String posSerialNumber = null;
        String posModel = null;
        String posBrand = null;
        String simNumber = null;
        String simOperator = null;

        if (terminal.getPosMachine() != null) {
            var pos = terminal.getPosMachine();
            posMachineId = pos.getId();
            posSerialNumber = pos.getSerialNumber();
            posModel = pos.getModelName();
            posBrand = pos.getBrand();
            if (pos.getAllocatedSimCard() != null) {
                simNumber = pos.getAllocatedSimCard().getMobileNumber();
                simOperator = pos.getAllocatedSimCard().getOperator();
            }
        }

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
                .posMachineId(posMachineId)
                .posSerialNumber(posSerialNumber)
                .posModel(posModel)
                .posBrand(posBrand)
                .simNumber(simNumber)
                .simOperator(simOperator)
                .dispatchedAt(terminal.getDispatchedAt())
                .dispatchedBy(terminal.getDispatchedBy())
                .branchReceivedAt(terminal.getBranchReceivedAt())
                .branchReceivedBy(terminal.getBranchReceivedBy())
                .acknowledgmentFilePath(terminal.getAcknowledgmentFilePath())
                .acknowledgmentUploadedAt(terminal.getAcknowledgmentUploadedAt())
                .acknowledgmentUploadedBy(terminal.getAcknowledgmentUploadedBy())
                .activatedAt(terminal.getActivatedAt())
                .activatedBy(terminal.getActivatedBy())
                .active(terminal.getStatus() == TerminalStatus.QR_CODE_DOWNLOADED)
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

        Map<String, String> uploadedDocs = new HashMap<>();
        if (entity.getDocuments() != null) {
            entity.getDocuments().forEach(doc -> {
                if (doc.getDocumentType() != null && doc.getFileName() != null) {
                    uploadedDocs.put(doc.getDocumentType(), doc.getFileName());
                }
            });
        }

        return ApplicationResponseDto.builder()
                .id(entity.getId())
                .applicationNo(entity.getApplicationNo())
                .agreementDate(entity.getAgreementDate())
                .branchId(entity.getBranch() != null ? entity.getBranch().getId() : null)
                .branchCode(entity.getBranch() != null ? entity.getBranch().getBranchCode() : "N/A")
                .branchName(entity.getBranch() != null ? entity.getBranch().getBranchName() : "N/A")
                .createdByFullName(entity.getCreatedBy() != null ? entity.getCreatedBy().getFullName() : "")
                .updatedByFullName(entity.getUpdatedBy() != null ? entity.getUpdatedBy().getFullName() : "")
                // 1. Business Information
                .merchantName(entity.getMerchantName())
                .outletName(entity.getOutletName() != null ? entity.getOutletName() : entity.getMerchantName())
                .outletAddress(entity.getOutletAddress() != null ? entity.getOutletAddress() : entity.getContactAddress())
                .contactAddress(entity.getContactAddress())
                .district(entity.getDistrict())
                .postalCode(entity.getPostalCode())
                .outletLocation(entity.getOutletLocation() != null ? entity.getOutletLocation() : "Urban")
                .tradeLicenseNo(entity.getTradeLicenseNo())
                .tin(entity.getTin())
                .bin(entity.getBin())
                .contactNo(entity.getContactNo())
                .smsNotificationMobile(entity.getSmsNotificationMobile() != null ? entity.getSmsNotificationMobile() : entity.getContactNo())
                .email(entity.getEmail())
                .headOfficeAddress(entity.getHeadOfficeAddress() != null ? entity.getHeadOfficeAddress() : entity.getCompanyAddress())
                .companyAddress(entity.getCompanyAddress())
                .headOfficePhone(entity.getHeadOfficePhone())
                .headOfficeEmail(entity.getHeadOfficeEmail())
                .contactPersonName(entity.getContactPersonName())
                .contactPersonDesignation(entity.getContactPersonDesignation())
                .contactPersonPostLocation(entity.getContactPersonPostLocation())
                .contactPersonPhone(entity.getContactPersonPhone())
                .contactPersonEmail(entity.getContactPersonEmail())
                // 2. Business Details
                .businessType(entity.getBusinessType())
                .merchantType(entity.getMerchantType())
                .ownerName(entity.getOwnerName())
                .proprietorAddress(entity.getProprietorAddress() != null ? entity.getProprietorAddress() : entity.getContactAddress())
                .proprietorNid(entity.getProprietorNid())
                .proprietorPhone(entity.getProprietorPhone() != null ? entity.getProprietorPhone() : entity.getContactNo())
                .proprietorEmail(entity.getProprietorEmail() != null ? entity.getProprietorEmail() : entity.getEmail())
                .natureOfBusiness(entity.getNatureOfBusiness())
                .merchantCategoryCode(entity.getMerchantCategoryCode())
                .floorAreaSqFt(entity.getFloorAreaSqFt())
                .spaceOwnership(entity.getSpaceOwnership() != null ? entity.getSpaceOwnership() : "Owned")
                .yearsInBusiness(entity.getYearsInBusiness())
                .yearsAtPresentAddress(entity.getYearsAtPresentAddress())
                .monthlyTurnover(entity.getMonthlyTurnover())
                .otherBankPos(entity.getOtherBankPos() != null ? entity.getOtherBankPos() : "No")
                // 3. Required Documents Flags & Uploads
                .hasTradeLicenseDoc(entity.isHasTradeLicenseDoc())
                .hasNidDoc(entity.isHasNidDoc())
                .hasPhotoDoc(entity.isHasPhotoDoc())
                .hasBankProofDoc(entity.isHasBankProofDoc())
                .hasTinCertDoc(entity.isHasTinCertDoc())
                .hasBinDoc(entity.isHasBinDoc())
                .hasPartnershipDeedDoc(entity.isHasPartnershipDeedDoc())
                .hasOtherDoc(entity.isHasOtherDoc())
                .uploadedDocuments(uploadedDocs)
                // 4. Settlement Information
                .paymentMethod(entity.getPaymentMethod())
                .settlementAccount(entity.getSettlementAccount())
                .accountName(entity.getAccountName())
                .bankName(entity.getBankName())
                .bankBranch(entity.getBankBranch())
                .routingNo(entity.getRoutingNo())
                // 5. Terminals
                .terminals(terminals)
                // 6. MDR Configuration
                .onUsMdrAccount(formatMdr(entity.getOnUsMdrAccount()))
                .onUsMdrCredit(formatMdr(entity.getOnUsMdrCredit()))
                .otherMdrAccount(formatMdr(entity.getOtherMdrAccount()))
                .otherMdrCredit(formatMdr(entity.getOtherMdrCredit()))
                // 7. Transaction Limit
                .dailyLimit(entity.getDailyLimit())
                .monthlyLimit(entity.getMonthlyLimit())
                .feesType(entity.getFeesType())
                // 8. Workflow
                .status(entity.getStatus())
                .mainStatus(com.uttarabank.bqrmerchantacquisition.domain.application.MainApplicationStatus.resolve(
                        entity.getStatus(), entity.getEffectiveProcessingSubStatus()))
                .mainStatusDisplayName(com.uttarabank.bqrmerchantacquisition.domain.application.MainApplicationStatus.resolve(
                        entity.getStatus(), entity.getEffectiveProcessingSubStatus()).getDisplayName())
                .processingSubStatus(entity.getEffectiveProcessingSubStatus())
                .subStatusDisplayName(com.uttarabank.bqrmerchantacquisition.domain.application.MainApplicationStatus.resolveSubStatusLabel(
                        entity.getStatus(), entity.getEffectiveProcessingSubStatus()))
                .processingStepIndex(entity.getEffectiveProcessingSubStatus() != null
                        ? entity.getEffectiveProcessingSubStatus().getStepNumber() : 0)
                .processingSubStatusAt(entity.getProcessingSubStatusAt())
                .processingSubStatusBy(entity.getProcessingSubStatusBy())
                .machineReceivedFromItcl(entity.isMachineReceivedFromItclConfirmed())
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
                // 1. Business Information
                .merchantName(entity.getMerchantName())
                .outletName(entity.getOutletName() != null ? entity.getOutletName() : entity.getMerchantName())
                .outletAddress(entity.getOutletAddress() != null ? entity.getOutletAddress() : entity.getContactAddress())
                .contactAddress(entity.getContactAddress())
                .districtId(entity.getDistrictRef() != null ? entity.getDistrictRef().getId() : null)
                .district(entity.getDistrict())
                .postalCode(entity.getPostalCode())
                .outletLocation(entity.getOutletLocation() != null ? entity.getOutletLocation() : "Urban")
                .tradeLicenseNo(entity.getTradeLicenseNo())
                .tin(entity.getTin())
                .bin(entity.getBin())
                .contactNo(entity.getContactNo())
                .smsNotificationMobile(entity.getSmsNotificationMobile() != null ? entity.getSmsNotificationMobile() : entity.getContactNo())
                .email(entity.getEmail())
                .headOfficeAddress(entity.getHeadOfficeAddress() != null ? entity.getHeadOfficeAddress() : entity.getCompanyAddress())
                .companyAddress(entity.getCompanyAddress())
                .headOfficePhone(entity.getHeadOfficePhone())
                .headOfficeEmail(entity.getHeadOfficeEmail())
                .contactPersonName(entity.getContactPersonName())
                .contactPersonDesignation(entity.getContactPersonDesignation())
                .contactPersonPostLocation(entity.getContactPersonPostLocation())
                .contactPersonPhone(entity.getContactPersonPhone())
                .contactPersonEmail(entity.getContactPersonEmail())
                // 2. Business Details
                .businessType(entity.getBusinessType())
                .merchantType(entity.getMerchantType())
                .ownerName(entity.getOwnerName())
                .proprietorAddress(entity.getProprietorAddress() != null ? entity.getProprietorAddress() : entity.getContactAddress())
                .proprietorNid(entity.getProprietorNid())
                .proprietorPhone(entity.getProprietorPhone() != null ? entity.getProprietorPhone() : entity.getContactNo())
                .proprietorEmail(entity.getProprietorEmail() != null ? entity.getProprietorEmail() : entity.getEmail())
                .natureOfBusiness(entity.getNatureOfBusiness())
                .merchantCategoryCode(entity.getMerchantCategoryCode())
                .floorAreaSqFt(entity.getFloorAreaSqFt())
                .spaceOwnership(entity.getSpaceOwnership() != null ? entity.getSpaceOwnership() : "Owned")
                .yearsInBusiness(entity.getYearsInBusiness())
                .yearsAtPresentAddress(entity.getYearsAtPresentAddress())
                .monthlyTurnover(entity.getMonthlyTurnover())
                .otherBankPos(entity.getOtherBankPos() != null ? entity.getOtherBankPos() : "No")
                // 3. Required Document Checkbox flags
                .docTradeLicense(entity.isHasTradeLicenseDoc())
                .docNationalId(entity.isHasNidDoc())
                .docPhoto(entity.isHasPhotoDoc())
                .docBankProof(entity.isHasBankProofDoc())
                .docTinCert(entity.isHasTinCertDoc())
                .docBin(entity.isHasBinDoc())
                .docPartnershipDeed(entity.isHasPartnershipDeedDoc())
                .docOther(entity.isHasOtherDoc())
                // 4. Settlement Information
                .paymentMethod(entity.getPaymentMethod())
                .settlementAccount(entity.getSettlementAccount())
                .accountName(entity.getAccountName())
                .bankName(entity.getBankName())
                .bankBranch(entity.getBankBranch())
                .routingNo(entity.getRoutingNo())
                // 5. Terminals
                .terminals(terminals)
                // 6. MDR Configuration
                .onUsMdrAccount(formatMdr(entity.getOnUsMdrAccount()))
                .onUsMdrCredit(formatMdr(entity.getOnUsMdrCredit()))
                .otherMdrAccount(formatMdr(entity.getOtherMdrAccount()))
                .otherMdrCredit(formatMdr(entity.getOtherMdrCredit()))
                // 7. Transaction Limit
                .dailyLimit(formatLimit(entity.getDailyLimit()))
                .monthlyLimit(formatLimit(entity.getMonthlyLimit()))
                .feesType(entity.getFeesType())
                // 8. Workflow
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
