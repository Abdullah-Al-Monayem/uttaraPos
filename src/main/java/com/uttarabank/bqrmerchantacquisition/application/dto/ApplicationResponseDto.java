package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.FeesType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponseDto {

    private Long id;
    private String applicationNo;
    private LocalDate agreementDate;

    // Branch & User
    private Long branchId;
    private String branchName;
    private String branchCode;
    private String createdByFullName;
    private String updatedByFullName;
    private String authorizedByFullName;
    private String approvedByFullName;

    // Merchant Information
    private String merchantName;
    private String ownerName;
    private String businessType;
    private String merchantType;
    private String contactNo;
    private String email;
    private String companyAddress;
    private String contactAddress;
    private String district;
    private String postalCode;

    // Settlement Information
    private String paymentMethod;
    private String settlementAccount;
    private String accountName;
    private String bankName;
    private String bankBranch;
    private String routingNo;

    // Terminal Information (one merchant application -> many terminals)
    private List<TerminalResponseDto> terminals;

    // MDR Configuration
    private BigDecimal onUsMdrAccount;
    private BigDecimal onUsMdrCredit;
    private BigDecimal otherMdrAccount;
    private BigDecimal otherMdrCredit;

    // Transaction Limit
    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
    private FeesType feesType;

    // Workflow
    private ApplicationStatus status;
    private String remarks;
    private String rejectionReason;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public long getPendingTerminalsCount() {
        if (terminals == null || terminals.isEmpty()) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.PENDING_APPROVAL
                          || t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.AUTHORIZED_BY_BRANCH)
                .count();
    }

    public long getActiveTerminalsCount() {
        if (terminals == null || terminals.isEmpty()) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.getStatus() != com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.PENDING_APPROVAL
                          && t.getStatus() != com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.AUTHORIZED_BY_BRANCH
                          && t.getStatus() != com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.REJECTED)
                .count();
    }

    public long getRejectedTerminalsCount() {
        if (terminals == null) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.REJECTED)
                .count();
    }

    public boolean isHasRejectedTerminals() {
        return getRejectedTerminalsCount() > 0;
    }

    public String getRejectedTerminalBadgeText() {
        long rejected = getRejectedTerminalsCount();
        if (rejected <= 0) {
            return null;
        }
        return rejected + " Terminal" + (rejected > 1 ? "s" : "") + " Rejected";
    }

    public long getQrReadyTerminalsCount() {
        if (terminals == null || terminals.isEmpty()) {
            return 0;
        }
        return terminals.stream()
                .filter(t -> t.isQrAvailable()
                          || t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.QR_CODE_UPLOADED
                          || t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.QR_CODE_DOWNLOADED)
                .count();
    }

    public boolean isHasQrReadyTerminals() {
        return getQrReadyTerminalsCount() > 0;
    }

    public boolean isHasPartialQrReady() {
        long ready = getQrReadyTerminalsCount();
        long total = (terminals != null) ? terminals.size() : 0;
        return ready > 0 && (ready < total || (status != ApplicationStatus.QR_CODE_UPLOADED && status != ApplicationStatus.QR_CODE_DOWNLOADED));
    }

    public String getQrReadyBadgeText() {
        long ready = getQrReadyTerminalsCount();
        long total = (terminals != null) ? terminals.size() : 0;
        if (ready <= 0) {
            return null;
        }
        if (total > 1) {
            return "Ready: " + ready + "/" + total;
        }
        return "Ready";
    }

    public boolean isAdditionalTerminalRequest() {
        return getPendingTerminalsCount() > 0 && getActiveTerminalsCount() > 0;
    }

    public boolean isHasTerminalsPendingBranchAuth() {
        if (status == ApplicationStatus.REJECTED || status == ApplicationStatus.DRAFT) {
            return false;
        }
        if (terminals == null || terminals.isEmpty()) {
            return false;
        }
        return terminals.stream()
                .anyMatch(t -> t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.PENDING_APPROVAL);
    }

    public boolean isHasTerminalsPendingCdApproval() {
        if (status == ApplicationStatus.REJECTED || status == ApplicationStatus.DRAFT) {
            return false;
        }
        if (terminals == null || terminals.isEmpty()) {
            return false;
        }
        return terminals.stream()
                .anyMatch(t -> t.getStatus() == com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus.AUTHORIZED_BY_BRANCH);
    }

    public String getNewTerminalBadgeText() {
        long pending = getPendingTerminalsCount();
        if (pending <= 0) {
            return null;
        }
        return "+" + pending + " New Terminal" + (pending > 1 ? "s" : "");
    }

    public String getDailyLimitInWords() {
        return convertToWords(dailyLimit);
    }

    public String getMonthlyLimitInWords() {
        return convertToWords(monthlyLimit);
    }

    private static String convertToWords(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "";
        }
        long num = amount.longValue();
        if (num <= 0) return "";

        String[] units = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
                "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

        String words = numToWords(num, units, tens).trim();
        return words.isEmpty() ? "" : words + " Taka Only";
    }

    private static String numToWords(long n, String[] units, String[] tens) {
        if (n == 0) return "";
        if (n < 20) return units[(int) n];
        if (n < 100) return tens[(int) (n / 10)] + (n % 10 != 0 ? " " + units[(int) (n % 10)] : "");
        if (n < 1000) return units[(int) (n / 100)] + " Hundred" + (n % 100 != 0 ? " " + numToWords(n % 100, units, tens) : "");
        if (n < 100000) return numToWords(n / 1000, units, tens) + " Thousand" + (n % 1000 != 0 ? " " + numToWords(n % 1000, units, tens) : "");
        if (n < 10000000) return numToWords(n / 100000, units, tens) + " Lakh" + (n % 100000 != 0 ? " " + numToWords(n % 100000, units, tens) : "");
        return numToWords(n / 10000000, units, tens) + " Crore" + (n % 10000000 != 0 ? " " + numToWords(n % 10000000, units, tens) : "");
    }
}
