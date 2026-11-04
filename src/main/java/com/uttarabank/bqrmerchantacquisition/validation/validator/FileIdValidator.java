package com.uttarabank.bqrmerchantacquisition.validation.validator;

import com.uttarabank.bqrmerchantacquisition.validation.annotation.FileId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for FILE_ID format (QRYYYYMMDD01).
 * Prefix: QR
 * Date: 8 digits (YYYYMMDD)
 * Batch: 2 digits (e.g. 01)
 */
public class FileIdValidator implements ConstraintValidator<FileId, String> {

    private static final Pattern FILE_ID_PATTERN = Pattern.compile("^QR\\d{8}\\d{2}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Let @NotBlank handle required check if needed
        }
        return FILE_ID_PATTERN.matcher(value.trim()).matches();
    }
}
