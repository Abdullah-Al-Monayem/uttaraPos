package com.uttarabank.bqrmerchantacquisition.validation;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.domain.application.FeesType;
import com.uttarabank.bqrmerchantacquisition.validation.enums.FeesTypeId;
import com.uttarabank.bqrmerchantacquisition.validation.enums.PaymentMode;
import com.uttarabank.bqrmerchantacquisition.validation.enums.SettlementProcess;
import com.uttarabank.bqrmerchantacquisition.validation.enums.TerminalType;
import com.uttarabank.bqrmerchantacquisition.validation.groups.SubmitGroup;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.groups.Default;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private ApplicationFormDto createValidDto() {
        return ApplicationFormDto.builder()
                .agreementDate(LocalDate.now())
                .merchantName("M/S Rahim Grocery Store")
                .ownerName("Md. Abdur Rahim")
                .businessType("Proprietorship")
                .merchantType("Retail POS")
                .contactNo("01711234567")
                .email("rahim.grocery@gmail.com")
                .companyAddress("Shop #12, Motijheel C/A, Dhaka")
                .contactAddress("House #45, Dhanmondi, Dhaka")
                .districtId(14L)
                .district("Dhaka")
                .postalCode("1000")
                .paymentMethod("Own Account")
                .settlementAccount("012712100012345")
                .accountName("MD. RAHIM GROCERY STORE")
                .terminals(new ArrayList<>(List.of(
                        TerminalFormDto.builder()
                                .terminalName("Counter-01")
                                .location("Motijheel Branch Outlet")
                                .terminalMobileNo("01711234567")
                                .mcc("5411")
                                .build()
                )))
                .onUsMdrAccount(new BigDecimal("0.0000"))
                .onUsMdrCredit(new BigDecimal("0.0150"))
                .otherMdrAccount(new BigDecimal("0.0070"))
                .otherMdrCredit(new BigDecimal("0.0180"))
                .dailyLimit(new BigDecimal("500000.00"))
                .monthlyLimit(new BigDecimal("10000000.00"))
                .feesType(FeesType.PERCENTAGE)
                .remarks("Test remark")
                .build();
    }

    private ApplicationFormDto createCompleteSubmitDto() {
        ApplicationFormDto dto = createValidDto();
        dto.setOutletName("Rahim Grocery Outlet");
        dto.setOutletAddress("Shop #12, Motijheel C/A, Dhaka");
        dto.setOutletLocation("Urban");
        dto.setTradeLicenseNo("TRAD/DNCC/012345/2026");
        dto.setTin("123456789012");
        dto.setBin("123456789");
        dto.setSmsNotificationMobile("01711234567");
        return dto;
    }

    @Test
    @DisplayName("Valid Application Form should pass all validations")
    void testValidApplicationForm() {
        ApplicationFormDto form = createValidDto();
        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Expected no violations for valid form");
    }

    @Test
    @DisplayName("Complete Submit Application Form should pass Default and SubmitGroup validations")
    void testCompleteSubmitApplicationFormPasses() {
        ApplicationFormDto form = createCompleteSubmitDto();
        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form, Default.class, SubmitGroup.class);
        assertTrue(violations.isEmpty(), "Expected no violations for complete submit form");
    }

    @Test
    @DisplayName("Draft validation (Default group) allows omitting SubmitGroup-only UI required fields")
    void testDraftAllowsOmittingSubmitOnlyFields() {
        ApplicationFormDto draft = createValidDto();
        draft.setOutletName("");
        draft.setOutletAddress("");
        draft.setPostalCode("");
        draft.setOutletLocation("");
        draft.setTradeLicenseNo("");
        draft.setTin("");
        draft.setBin("");
        draft.setSmsNotificationMobile("");

        Set<ConstraintViolation<ApplicationFormDto>> draftViolations = validator.validate(draft, Default.class);
        assertTrue(draftViolations.isEmpty(), "Draft validation should allow blank SubmitGroup-only fields");
    }

    @Test
    @DisplayName("SubmitGroup enforces all UI-required Business Information fields")
    void testSubmitGroupRejectsMissingUiRequiredFields() {
        ApplicationFormDto form = createValidDto(); // omits outletName, outletAddress, outletLocation, tradeLicenseNo, tin, bin, smsNotificationMobile
        form.setPostalCode("");

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form, Default.class, SubmitGroup.class);
        assertFalse(violations.isEmpty());

        List<String> expectedFields = List.of(
                "outletName", "outletAddress", "postalCode", "outletLocation",
                "tradeLicenseNo", "tin", "bin", "smsNotificationMobile"
        );
        for (String field : expectedFields) {
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(field)),
                    "Expected SubmitGroup violation for field: " + field);
        }
    }

    @Test
    @DisplayName("IBFT payment method requires bankName, bankBranch, and routingNo under SubmitGroup")
    void testIbftConditionalValidationUnderSubmitGroup() {
        ApplicationFormDto form = createCompleteSubmitDto();
        form.setPaymentMethod("IBFT");
        form.setBankName("");
        form.setBankBranch(null);
        form.setRoutingNo("");

        // Draft validation remains lenient on empty IBFT fields
        Set<ConstraintViolation<ApplicationFormDto>> draftViolations = validator.validate(form, Default.class);
        assertTrue(draftViolations.isEmpty(), "Draft validation should allow incomplete IBFT fields");

        // Final submission requires all IBFT fields
        Set<ConstraintViolation<ApplicationFormDto>> submitViolations = validator.validate(form, Default.class, SubmitGroup.class);
        assertFalse(submitViolations.isEmpty());
        assertTrue(submitViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bankName")));
        assertTrue(submitViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bankBranch")));
        assertTrue(submitViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("routingNo")));

        // Valid IBFT fields pass SubmitGroup
        form.setBankName("Sonali Bank PLC");
        form.setBankBranch("Motijheel Corporate Branch");
        form.setRoutingNo("200260145");
        submitViolations = validator.validate(form, Default.class, SubmitGroup.class);
        assertTrue(submitViolations.isEmpty(), "Complete IBFT form should pass SubmitGroup validation");
    }

    @Test
    @DisplayName("Legal Name and Commercial/Outlet Name reject numbers-only input and accept names with letters")
    void testMerchantAndOutletNameRequireLetters() {
        ApplicationFormDto form = createCompleteSubmitDto();
        form.setMerchantName("123456");
        form.setOutletName("987654");

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form, Default.class, SubmitGroup.class);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("merchantName")),
                "Expected numbers-only merchantName to fail");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("outletName")),
                "Expected numbers-only outletName to fail");

        form.setMerchantName("Uttara Foods & Consumer Products Ltd");
        form.setOutletName("A1 Bakeries - Motijheel (Branch 2)");
        violations = validator.validate(form, Default.class, SubmitGroup.class);
        assertTrue(violations.isEmpty(), "Expected valid business/outlet names containing letters to pass");
    }

    @Test
    @DisplayName("TIN, BIN, and Head Office Phone reject non-numeric characters and accept digits only")
    void testNumericOnlyTinBinAndHeadOfficePhone() {
        ApplicationFormDto form = createCompleteSubmitDto();
        form.setTin("123456ABC");
        form.setBin("987-654");
        form.setHeadOfficePhone("02-9876543");

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form, Default.class, SubmitGroup.class);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("tin")),
                "Expected non-numeric TIN to fail");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bin")),
                "Expected non-numeric BIN to fail");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("headOfficePhone")),
                "Expected non-numeric Head Office Phone to fail");

        form.setTin("123456789012");
        form.setBin("123456789");
        form.setHeadOfficePhone("029876543");
        violations = validator.validate(form, Default.class, SubmitGroup.class);
        assertTrue(violations.isEmpty(), "Expected numeric-only TIN, BIN, and Head Office Phone to pass");
    }

    @Test
    @DisplayName("Invalid BD mobile number should fail validation")
    void testInvalidMobileNumber() {
        ApplicationFormDto form = createValidDto();
        form.setContactNo("012345"); // too short

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("contactNo")));

        form.setContactNo("02111234567"); // starts with 02
        violations = validator.validate(form);
        assertFalse(violations.isEmpty());
    }

    @Test
    @DisplayName("Invalid MCC should fail validation")
    void testInvalidMcc() {
        ApplicationFormDto form = createValidDto();
        form.getTerminals().get(0).setMcc("123"); // 3 digits instead of 4

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("terminals[0].mcc")));

        form.getTerminals().get(0).setMcc("541a"); // non-numeric
        violations = validator.validate(form);
        assertFalse(violations.isEmpty());
    }

    @Test
    @DisplayName("Daily Limit exceeding Monthly Limit should fail cross-field validation")
    void testDailyLimitExceedingMonthlyLimit() {
        ApplicationFormDto form = createValidDto();
        form.setDailyLimit(new BigDecimal("20000000.00"));
        form.setMonthlyLimit(new BigDecimal("10000000.00"));

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Daily limit cannot exceed monthly limit")));
    }

    @Test
    @DisplayName("Negative or >100% MDR values should fail validation")
    void testMdrValidation() {
        ApplicationFormDto form = createValidDto();
        form.setOnUsMdrAccount(new BigDecimal("-0.01"));

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("onUsMdrAccount")));

        form.setOnUsMdrAccount(new BigDecimal("105.00"));
        violations = validator.validate(form);
        assertFalse(violations.isEmpty());
    }

    @Test
    @DisplayName("Test fixed-value enums")
    void testFixedValueEnums() {
                
        assertTrue(TerminalType.isValid(1));
        assertTrue(TerminalType.isValid(2));
        assertFalse(TerminalType.isValid(3));

        assertTrue(SettlementProcess.isValid(1));
        assertTrue(SettlementProcess.isValid(2));
        assertTrue(SettlementProcess.isValid(3));
        assertFalse(SettlementProcess.isValid(4));

        assertTrue(PaymentMode.isValid(1));
        assertTrue(PaymentMode.isValid(2));
        assertFalse(PaymentMode.isValid(3));

        assertTrue(FeesTypeId.isValid(1));
        assertTrue(FeesTypeId.isValid(2));
        assertTrue(FeesTypeId.isValid(3));
        assertFalse(FeesTypeId.isValid(4));
    }

    @Test
    @DisplayName("Valid Account Names in English, Bangla, and permitted punctuation should pass")
    void testValidAccountNames() {
        String[] validNames = {
                "Md. Abdur Rahim",
                "RAHIM GROCERY STORE",
                "\u09B0\u09B9\u09BF\u09AE \u098F\u09A8\u09CD\u099F\u09BE\u09B0\u09AA\u09CD\u09B0\u09BE\u0987\u099C",
                "\u09AE\u09C7\u09B8\u09BE\u09B0\u09CD\u09B8 \u0995-\u0996 \u099F\u09CD\u09B0\u09C7\u09A1\u09BE\u09B0\u09CD\u09B8",
                "Rahim's Super-Shop",
                "Mr. John O'Connor-Smith",
                "\u09AE\u09C7\u09B8\u09BE\u09B0\u09CD\u09B8 \u099C\u09A8'\u09B8 \u099F\u09CD\u09B0\u09C7\u09A1\u09BF\u0982"
        };

        for (String name : validNames) {
            ApplicationFormDto form = createValidDto();
            form.setAccountName(name);
            Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
            assertTrue(violations.isEmpty(), "Expected no violations for valid account name: " + name);
        }
    }

    @Test
    @DisplayName("Invalid Account Names with disallowed characters should fail validation")
    void testInvalidAccountNames() {
        String[] invalidNames = {
                "Rahim / Store",
                "Shop #12",
                "Rahim@Shop",
                "Store & Co.",
                "Store (Main)",
                "Rahim123",
                "\u09AE\u09C7\u09B8\u09BE\u09B0\u09CD\u09B8/\u09B0\u09B9\u09BF\u09AE"
        };

        for (String name : invalidNames) {
            ApplicationFormDto form = createValidDto();
            form.setAccountName(name);
            Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
            assertFalse(violations.isEmpty(), "Expected validation failure for invalid account name: " + name);
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("accountName")),
                    "Expected violation on accountName for: " + name);
        }
    }

    @Test
    @DisplayName("Valid Settlement Accounts (8-17 digits with product code 121, 122, or 141) should pass")
    void testValidSettlementAccounts() {
        String[] validAccounts = {
                "12100012",              // 8 digits remote/IBFT starting with 121
                "1220001234567",         // 13 digits remote/IBFT starting with 122
                "1411234567890123",      // 16 digits remote/IBFT starting with 141
                "12112345678901234",     // 17 digits remote/IBFT starting with 121
                "012712100012345",       // 15 digits local branch (0127 + 121...)
                "127112200012345",       // 15 digits local branch (1271 + 122...)
                "118014100012345"        // 15 digits local branch (1180 + 141...)
        };

        for (String acc : validAccounts) {
            ApplicationFormDto form = createValidDto();
            form.setSettlementAccount(acc);
            Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
            assertTrue(violations.isEmpty(), "Expected no violations for valid settlement account: " + acc);
        }

        // IBFT also enforces 121/122/141 product code
        ApplicationFormDto ibftForm = createValidDto();
        ibftForm.setPaymentMethod("IBFT");
        ibftForm.setSettlementAccount("122123456789");
        assertTrue(validator.validate(ibftForm).isEmpty(), "Expected IBFT account with 122 precode to pass");
    }

    @Test
    @DisplayName("Invalid Settlement Accounts (< 8, > 17 digits, non-numeric, or invalid product code) should fail")
    void testInvalidSettlementAccounts() {
        String[] invalidAccounts = {
                "1214567",               // 7 digits (too short, min is 8)
                "121123456789012345",    // 18 digits (too long, max is 17)
                "012711000123456",       // 15 digits local branch with invalid product code 110
                "127112300012345",       // 15 digits local branch with invalid product code 123
                "127114200012345",       // 15 digits local branch with invalid product code 142
                "11012345678",           // 11 digits remote/IBFT with invalid product code 110
                "12345678",              // 8 digits remote/IBFT with invalid product code 123
                "01271210001234A",       // Contains letter
                "0127-1210-12345",       // Contains hyphens
                "0127 1210 12345"        // Contains spaces
        };

        for (String acc : invalidAccounts) {
            ApplicationFormDto form = createValidDto();
            form.setSettlementAccount(acc);
            Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
            assertFalse(violations.isEmpty(), "Expected validation failure for invalid settlement account: " + acc);
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("settlementAccount")),
                    "Expected violation on settlementAccount for: " + acc);
        }

        // IBFT rejects accounts without 121/122/141 product code
        ApplicationFormDto ibftInvalid = createValidDto();
        ibftInvalid.setPaymentMethod("IBFT");
        ibftInvalid.setSettlementAccount("99912345678");
        Set<ConstraintViolation<ApplicationFormDto>> ibftViolations = validator.validate(ibftInvalid);
        assertTrue(ibftViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("settlementAccount")),
                "Expected IBFT account without 121/122/141 precode to fail");
    }

    @Test
    @DisplayName("Valid IBFT fields should pass validation")
    void testValidIbftFields() {
        ApplicationFormDto form = createValidDto();
        form.setPaymentMethod("IBFT");
        form.setBankName("Sonali Bank PLC");
        form.setBankBranch("Motijheel Principal Branch");
        form.setRoutingNo("200260145");

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Expected no violations for valid IBFT details");
    }

    @Test
    @DisplayName("Invalid IBFT fields (numbers in bank name/branch, non-9-digit routing no) should fail validation")
    void testInvalidIbftFields() {
        ApplicationFormDto form = createValidDto();
        form.setPaymentMethod("IBFT");
        form.setBankName("Bank 123"); // contains numbers
        form.setBankBranch("Branch #4"); // contains # and numbers
        form.setRoutingNo("12345"); // only 5 digits

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bankName")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("bankBranch")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("routingNo")));
    }

    @Test
    @DisplayName("Remarks exceeding 250 characters should fail validation")
    void testRemarksExceeding250Characters() {
        ApplicationFormDto form = createValidDto();
        form.setRemarks("A".repeat(251));

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("remarks")));
    }

    @Test
    @DisplayName("Remarks with standard sentence characters should pass validation")
    void testRemarksWithSentenceCharacters() {
        ApplicationFormDto form = createValidDto();
        form.setRemarks("Merchant has 3 outlets! Contact: 01711234567, email: test@example.com (Motijheel branch) - Retail & Grocery 100%. \u09AC\u09BE\u0982\u09B2\u09BE \u09A8\u09CB\u099F\u0964");

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Expected remarks with sentence characters to be valid");
    }

    @Test
    @DisplayName("Remarks with invalid special characters like < > ~ ` should fail validation")
    void testRemarksWithInvalidSpecialCharacters() {
        ApplicationFormDto form = createValidDto();
        form.setRemarks("Invalid characters: <script>alert('xss')</script> ~ ` ^");

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("remarks")));
    }

    @Test
    @DisplayName("TerminalFormDto with only MCC set should pass validation when optional terminal fields are omitted")
    void testMccOnlyTerminalPassesValidation() {
        ApplicationFormDto form = createValidDto();
        form.setTerminals(new ArrayList<>(List.of(
                TerminalFormDto.builder().mcc("5411").build(),
                TerminalFormDto.builder().terminalName("").location("").terminalMobileNo("").mcc("5812").build()
        )));

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Expected no violations for MCC-only terminals");

        form.getTerminals().get(0).setTerminalMobileNo("0123");
        violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("terminals[0].terminalMobileNo")));
    }

    @Test
    @DisplayName("ApplicationFormDto should pass validation when On-us (Credit), Other (Acc.), and Other (Credit) MDRs are omitted")
    void testOptionalSecondaryMdrFieldsPassWhenOmitted() {
        ApplicationFormDto form = createValidDto();
        form.setOnUsMdrCredit(null);
        form.setOtherMdrAccount(null);
        form.setOtherMdrCredit(null);

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Expected no violations when secondary MDR fields are null");
    }

    @Test
    @DisplayName("ApplicationFormDto should pass validation when dailyLimit and monthlyLimit are omitted")
    void testOmittedTransactionLimitsPassValidation() {
        ApplicationFormDto form = createValidDto();
        form.setDailyLimit(null);
        form.setMonthlyLimit(null);

        Set<ConstraintViolation<ApplicationFormDto>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Expected no violations when transaction limits are null");
    }
}
