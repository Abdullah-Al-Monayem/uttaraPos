package com.uttarabank.bqrmerchantacquisition.application.dto;

import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.FeesType;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.BdMobileNumber;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.SettlementAccountNumber;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.ValidIbftSettlement;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.ValidTransactionLimit;
import com.uttarabank.bqrmerchantacquisition.validation.groups.SubmitGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ValidTransactionLimit
@ValidIbftSettlement(groups = SubmitGroup.class)
public class ApplicationFormDto {

    private Long id;

    private String applicationNo;

    @NotNull(message = "Agreement Date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate agreementDate;

    // Branch & User Information
    private Long branchId;

    // ==========================================
    // 1. Business Information (Part 1 Sample)
    // ==========================================
    @NotBlank(message = "Legal Name is required")
    @Size(max = 150, message = "Legal Name cannot exceed 150 characters")
    @Pattern(regexp = "^$|^(?=.*[a-zA-Z\\u0980-\\u09FF])[a-zA-Z0-9\\u0980-\\u09FF\\s.&'/,()-]+$",
            message = "Legal Name must contain letters and cannot be numbers only")
    private String merchantName; // Legal Name

    @NotBlank(groups = SubmitGroup.class, message = "Commercial/Outlet Name is required")
    @Size(max = 150, message = "Commercial/Outlet Name cannot exceed 150 characters")
    @Pattern(regexp = "^$|^(?=.*[a-zA-Z\\u0980-\\u09FF])[a-zA-Z0-9\\u0980-\\u09FF\\s.&'/,()-]+$",
            message = "Commercial/Outlet Name must contain letters and cannot be numbers only")
    private String outletName; // Commercial/Outlet Name

    @NotBlank(groups = SubmitGroup.class, message = "Outlet Address is required")
    @Size(max = 300, message = "Outlet Address cannot exceed 300 characters")
    private String outletAddress; // Outlet Address

    private String contactAddress; // Preserved for compatibility

    @NotNull(message = "City / District is required")
    private Long districtId;

    private String district;

    @NotBlank(groups = SubmitGroup.class, message = "Postal Code is required")
    @Pattern(regexp = "^$|^\\d{4}$", message = "Postal code must be exactly 4 digits")
    private String postalCode;

    @NotBlank(groups = SubmitGroup.class, message = "Outlet Location is required")
    @Pattern(regexp = "^$|^(?i)(Urban|Rural)$", message = "Outlet location must be either Urban or Rural")
    private String outletLocation; // Urban / Rural

    @NotBlank(groups = SubmitGroup.class, message = "Trade License No. is required")
    @Size(max = 50, message = "Trade License No. cannot exceed 50 characters")
    private String tradeLicenseNo;

    @NotBlank(groups = SubmitGroup.class, message = "TIN/e-TIN is required")
    @Size(max = 50, message = "TIN/e-TIN cannot exceed 50 characters")
    @Pattern(regexp = "^$|^\\d+$", message = "TIN/e-TIN must contain only numbers")
    private String tin;

    @NotBlank(groups = SubmitGroup.class, message = "BIN is required")
    @Size(max = 50, message = "BIN cannot exceed 50 characters")
    @Pattern(regexp = "^$|^\\d+$", message = "BIN must contain only numbers")
    private String bin;

    @NotBlank(message = "Phone/Mobile is required")
    @BdMobileNumber
    private String contactNo;

    @NotBlank(groups = SubmitGroup.class, message = "SMS Notification Mobile is required")
    @Pattern(regexp = "^$|^01[3-9]\\d{8}$", message = "SMS Notification Mobile must be a valid 11-digit Bangladeshi mobile number (01XXXXXXXXX)")
    private String smsNotificationMobile;

    @Email(message = "Please provide a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

    // Head Office Details
    @Size(max = 300, message = "Head Office Address cannot exceed 300 characters")
    private String headOfficeAddress;

    private String companyAddress; // Preserved for compatibility

    @Pattern(regexp = "^$|^\\d{6,20}$", message = "Head Office Phone must contain 6 to 20 numeric digits")
    private String headOfficePhone;

    @Email(message = "Head Office Email must be a valid email address")
    @Size(max = 100, message = "Head Office Email cannot exceed 100 characters")
    private String headOfficeEmail;

    // Contact Person Details
    @Size(max = 150, message = "Contact Person Name cannot exceed 150 characters")
    @Pattern(regexp = "^$|^[a-zA-Z\\s.]+$", message = "Contact Person Name can only contain letters, spaces, and dot(.)")
    private String contactPersonName;

    @Size(max = 100, message = "Designation cannot exceed 100 characters")
    private String contactPersonDesignation;

    @Size(max = 150, message = "Post Location cannot exceed 150 characters")
    private String contactPersonPostLocation;

    @Pattern(regexp = "^$|^01[3-9]\\d{8}$", message = "Contact Person Mobile must be a valid 11-digit Bangladeshi mobile number (01XXXXXXXXX)")
    private String contactPersonPhone;

    @Email(message = "Contact Person Email must be a valid email address")
    @Size(max = 100, message = "Contact Person Email cannot exceed 100 characters")
    private String contactPersonEmail;

    // ==========================================
    // 2. Business Details (Part 2 Sample)
    // ==========================================
    @NotBlank(message = "Business Type is required")
    @Size(max = 100, message = "Business Type cannot exceed 100 characters")
    private String businessType; // Sole Proprietorship, Partnership, Limited Company, Other

    private String merchantType;

    @NotBlank(message = "Name of Proprietor/Managing Director/Representative is required")
    @Size(max = 150, message = "Owner Name cannot exceed 150 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.]+$", message = "Owner Name can only contain letters, spaces, and dot(.)")
    private String ownerName;

    @Size(max = 300, message = "Proprietor Address cannot exceed 300 characters")
    private String proprietorAddress;

    @Pattern(regexp = "^$|^\\d{10}$|^\\d{13}$|^\\d{17}$", message = "NID must be 10, 13, or 17 numeric digits")
    private String proprietorNid;

    @Pattern(regexp = "^$|^01[3-9]\\d{8}$", message = "Proprietor Phone must be a valid 11-digit Bangladeshi mobile number (01XXXXXXXXX)")
    private String proprietorPhone;

    @Email(message = "Proprietor Email must be a valid email address")
    @Size(max = 100, message = "Proprietor Email cannot exceed 100 characters")
    private String proprietorEmail;

    @Size(max = 150, message = "Nature of Business cannot exceed 150 characters")
    private String natureOfBusiness;

    @Size(max = 20, message = "MCC code cannot exceed 20 characters")
    private String merchantCategoryCode;

    @Size(max = 50, message = "Floor area cannot exceed 50 characters")
    private String floorAreaSqFt;

    @Pattern(regexp = "^$|^(?i)(Owned|Rented)$", message = "Space Ownership must be either Owned or Rented")
    private String spaceOwnership; // Owned / Rented

    @Min(value = 0, message = "Years in Business cannot be negative")
    @Max(value = 150, message = "Years in Business is too large")
    private Integer yearsInBusiness;

    @Min(value = 0, message = "Years at Present Address cannot be negative")
    @Max(value = 150, message = "Years at Present Address is too large")
    private Integer yearsAtPresentAddress;

    @DecimalMin(value = "0.0", inclusive = true, message = "Monthly turnover cannot be negative")
    private BigDecimal monthlyTurnover;

    @Pattern(regexp = "^$|^(?i)(Yes|No)$", message = "Other Bank POS must be either Yes or No")
    private String otherBankPos; // Yes / No

    // ==========================================
    // 3. Settlement Information & Terminals (Part 3 Sample)
    // ==========================================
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

    // Terminal Information (optional in application form; auto-created for merchant if omitted)
    @Builder.Default
    private List<@Valid TerminalFormDto> terminals = new ArrayList<>();

    // ==========================================
    // 4. MDR Configuration & Limits (Unlocked)
    // ==========================================
    @NotNull(message = "On-us MDR (Account) is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "On-us MDR (Account) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "On-us MDR (Account) cannot exceed 100%")
    private BigDecimal onUsMdrAccount;

    @DecimalMin(value = "0.0", inclusive = true, message = "On-us MDR (Credit) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "On-us MDR (Credit) cannot exceed 100%")
    private BigDecimal onUsMdrCredit;

    @DecimalMin(value = "0.0", inclusive = true, message = "Other MDR (Account) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "Other MDR (Account) cannot exceed 100%")
    private BigDecimal otherMdrAccount;

    @DecimalMin(value = "0.0", inclusive = true, message = "Other MDR (Credit) cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true, message = "Other MDR (Credit) cannot exceed 100%")
    private BigDecimal otherMdrCredit;

    // Transaction Limit
    @DecimalMin(value = "0.01", message = "Daily Limit must be greater than 0")
    private BigDecimal dailyLimit;

    @DecimalMin(value = "0.01", message = "Monthly Limit must be greater than 0")
    private BigDecimal monthlyLimit;

    @Builder.Default
    private FeesType feesType = FeesType.PERCENTAGE;

    // ==========================================
    // 5. Required Documents (Part 3 Sample)
    // ==========================================
    private boolean docTradeLicense;
    private MultipartFile tradeLicenseFile;

    private boolean docNationalId;
    private MultipartFile nidFile;

    private boolean docPhoto;
    private MultipartFile photoFile;

    private boolean docBankProof;
    private MultipartFile bankProofFile;

    private boolean docTinCert;
    private MultipartFile tinCertFile;

    private boolean docBin;
    private MultipartFile binFile;

    private boolean docPartnershipDeed;
    private MultipartFile partnershipDeedFile;

    private boolean docOther;
    private MultipartFile otherDocFile;

    // ==========================================
    // 6. Application Form Upload & Remarks
    // ==========================================
    private MultipartFile applicationFormFile;

    @Size(max = 250, message = "Remarks cannot exceed 250 characters")
    @Pattern(regexp = "^$|^[-a-zA-Z0-9\\u0980-\\u09FF\\u0964\\u0965\\s.,_'\"/()?!:;&%+#@\r\n]{0,250}$", message = "Remarks contain unsupported special characters")
    private String remarks;

    // Workflow
    private ApplicationStatus status;

    // Helper getters to keep companyAddress & contactAddress synced
    public String getCompanyAddress() {
        return headOfficeAddress != null && !headOfficeAddress.isBlank() ? headOfficeAddress : companyAddress;
    }

    public String getContactAddress() {
        return outletAddress != null && !outletAddress.isBlank() ? outletAddress : contactAddress;
    }
}
