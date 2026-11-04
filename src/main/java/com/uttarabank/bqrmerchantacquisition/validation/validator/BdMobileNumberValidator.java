package com.uttarabank.bqrmerchantacquisition.validation.validator;

import com.uttarabank.bqrmerchantacquisition.validation.annotation.BdMobileNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for Bangladesh Mobile Number.
 * Rule: Exactly 11 digits starting with 01 (e.g. 013, 014, 015, 016, 017, 018, 019).
 */
public class BdMobileNumberValidator implements ConstraintValidator<BdMobileNumber, String> {

    private static final Pattern BD_MOBILE_PATTERN = Pattern.compile("^01[3-9]\\d{8}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Let @NotBlank handle required check if needed
        }
        return BD_MOBILE_PATTERN.matcher(value.trim()).matches();
    }
}
