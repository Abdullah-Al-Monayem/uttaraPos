package com.uttarabank.bqrmerchantacquisition.validation.validator;

import com.uttarabank.bqrmerchantacquisition.validation.annotation.SettlementAccountNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Dedicated Validator for Settlement Account Number.
 * 
 * Configurable rule: Ensures non-blank account number with basic length checks (8 to 30 characters).
 * TODO: Integrate specific CBS (Core Banking Solution) check-digit algorithm or branch-specific 
 * account structure once bank format specifications are finalized.
 */
public class SettlementAccountNumberValidator implements ConstraintValidator<SettlementAccountNumber, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Let @NotBlank handle mandatory check
        }

        String trimmed = value.trim();

        // Must be between 8 and 17 numeric digits
        if (trimmed.length() < 8 || trimmed.length() > 17) {
            return false;
        }

        // Must contain only numeric digits
        return trimmed.chars().allMatch(Character::isDigit);
    }
}
