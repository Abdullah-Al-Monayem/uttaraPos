package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.FeesType;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.BdMobileNumber;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.SettlementAccountNumber;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.ValidTransactionLimit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ValidTransactionLimit
public class ApplicationFormDto {

    private Long id;

    private String applicationNo;

    @NotNull(message = "Agreement Date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate agreementDate;

    // Branch & User Information
    private Long branchId;

    // Merchant Information
    @NotBlank(message = "Merchant Name is required")
    @Size(max = 150, message = "Merchant Name cannot exceed 150 characters")
    private String merchantName;

    @NotBlank(message = "Owner Name is required")
    @Size(max = 150, message = "Owner Name cannot exceed 150 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.]+$", message = "Owner Name can only contain letters, spaces, and dot(.)")
    private String ownerName;

    @NotBlank(message = "Business Type is required")
    @Size(max = 100, message = "Business Type cannot exceed 100 characters")
    private String businessType;

    @NotBlank(message = "Merchant Type is required")
    @Size(max = 100, message = "Merchant Type cannot exceed 100 characters")
    private String merchantType;

    @NotBlank(message = "Contact No is required")
    @BdMobileNumber
    private String contactNo;

    @Email(message = "Please provide a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

    @NotBlank(message = "Company Address is required")
    @Size(max = 300, message = "Company Address cannot exceed 300 characters")
    private String companyAddress;

    @NotBlank(message = "Contact Address is required")
    @Size(max = 300, message = "Contact Address cannot exceed 300 characters")
    private String contactAddress;

    @NotNull(message = "District is required")
    private Long districtId;

    private String district;

    @Pattern(regexp = "^$|^\\d{4}$", message = "Postal code must be exactly 4 digits")
    private String postalCode;

    // Settlement Information
    @NotBlank(message = "Payment Method is required")
    @Size(max = 50, message = "Payment Method cannot exceed 50 characters")
    private String paymentMethod;

    @NotBlank(message = "Settlement Account is required")
    @SettlementAccountNumber
    private String settlementAccount;

    @NotBlank(message = "Account Name is required")
    @Size(max = 150, message = "Account Name cannot exceed 150 characters")
    @Pattern(regexp = "^[a-zA-Z\\u0980-\\u09FF\\s.\\-']+$", message = "Account Name can only contain English or Bangla letters, spaces, and . - '")
    private String accountName;

    // IBFT Settlement Information
    @Size(max = 150, message = "Bank Name cannot exceed 150 characters")
    @Pattern(regexp = "^$|^[A-Za-z\\s.]+$", message = "Bank Name can only contain English letters (no numbers)")
    private String bankName;

    @Size(max = 150, message = "Branch Name cannot exceed 150 characters")
    @Pattern(regexp = "^$|^[A-Za-z\\s.]+$", message = "Branch Name can only contain English letters (no numbers)")
    private String bankBranch;

    @Pattern(regexp = "^$|^\\d{9}$", message = "Routing No must be exactly 9 numeric digits")
    private String routingNo;

    // Terminal Information (one merchant application -> many terminals)
    @NotEmpty(message = "At least one terminal is required")
    private List<@Valid TerminalFormDto> terminals;

    // MDR Configuration
    @NotNull(message = "On-us MDR (Account) is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "On-us MDR (Account) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "On-us MDR (Account) cannot exceed 100%")
    private BigDecimal onUsMdrAccount;

    @NotNull(message = "On-us MDR (Credit) is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "On-us MDR (Credit) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "On-us MDR (Credit) cannot exceed 100%")
    private BigDecimal onUsMdrCredit;

    @NotNull(message = "Other MDR (Account) is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Other MDR (Account) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "Other MDR (Account) cannot exceed 100%")
    private BigDecimal otherMdrAccount;

    @NotNull(message = "Other MDR (Credit) is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Other MDR (Credit) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "Other MDR (Credit) cannot exceed 100%")
    private BigDecimal otherMdrCredit;

    // Transaction Limit
    @NotNull(message = "Daily Limit is required")
    @DecimalMin(value = "0.01", message = "Daily Limit must be greater than 0")
    private BigDecimal dailyLimit;

    @NotNull(message = "Monthly Limit is required")
    @DecimalMin(value = "0.01", message = "Monthly Limit must be greater than 0")
    private BigDecimal monthlyLimit;

    @Builder.Default
    private FeesType feesType = FeesType.PERCENTAGE;

    // Workflow
    private ApplicationStatus status;

    @Size(max = 250, message = "Remarks cannot exceed 250 characters")
    @Pattern(regexp = "^$|^[-a-zA-Z0-9\\u0980-\\u09FF\\u0964\\u0965\\s.,_'\"/()?!:;&%+#@\r\n]{0,250}$", message = "Remarks contain unsupported special characters")
    private String remarks;

    private org.springframework.web.multipart.MultipartFile applicationFormFile;
}
