package com.uttarabank.bqrmerchantacquisition.validation.validator;

import com.uttarabank.bqrmerchantacquisition.validation.annotation.MccCode;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for MCC.
 * Rule: Exactly 4 numeric digits.
 */
public class MccCodeValidator implements ConstraintValidator<MccCode, String> {

    private static final Pattern MCC_PATTERN = Pattern.compile("^\\d{4}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Let @NotBlank handle required check if needed
        }
        return MCC_PATTERN.matcher(value.trim()).matches();
    }
}
