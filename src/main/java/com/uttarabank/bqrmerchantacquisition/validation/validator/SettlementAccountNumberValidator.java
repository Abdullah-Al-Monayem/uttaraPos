package com.uttarabank.bqrmerchantacquisition.validation.validator;

import com.uttarabank.bqrmerchantacquisition.validation.annotation.SettlementAccountNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Dedicated Validator for Settlement Account Number.
 *
 * Enforces numeric 8 to 17 digit account numbers with valid product codes (121, 122, or 141):
 * - Remote branch / IBFT: 8 to 17 digits starting with 121, 122, or 141
 * - Local branch: 4-digit branch code + 11-digit account starting with 121, 122, or 141 (15 digits total)
 */
public class SettlementAccountNumberValidator implements ConstraintValidator<SettlementAccountNumber, String> {

    private static final Pattern VALID_SETTLEMENT_ACCOUNT_PATTERN =
            Pattern.compile("^(?:(?:121|122|141)\\d{5,14}|\\d{4}(?:121|122|141)\\d{8})$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Let @NotBlank handle mandatory check
        }

        String trimmed = value.trim();
        return VALID_SETTLEMENT_ACCOUNT_PATTERN.matcher(trimmed).matches();
    }
}
