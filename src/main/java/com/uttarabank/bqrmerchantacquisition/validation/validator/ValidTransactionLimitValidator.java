package com.uttarabank.bqrmerchantacquisition.validation.validator;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.ValidTransactionLimit;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

/**
 * Cross-field Validator for Daily Limit vs Monthly Limit.
 */
public class ValidTransactionLimitValidator implements ConstraintValidator<ValidTransactionLimit, ApplicationFormDto> {

    @Override
    public boolean isValid(ApplicationFormDto form, ConstraintValidatorContext context) {
        if (form == null) {
            return true;
        }

        BigDecimal dailyLimit = form.getDailyLimit();
        BigDecimal monthlyLimit = form.getMonthlyLimit();

        if (dailyLimit == null || monthlyLimit == null) {
            return true; // Let individual @NotNull handle missing values
        }

        if (dailyLimit.compareTo(monthlyLimit) > 0) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Daily limit cannot exceed monthly limit")
                    .addPropertyNode("dailyLimit")
                    .addConstraintViolation();
            context.buildConstraintViolationWithTemplate("Monthly limit must be greater than or equal to daily limit")
                    .addPropertyNode("monthlyLimit")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}
