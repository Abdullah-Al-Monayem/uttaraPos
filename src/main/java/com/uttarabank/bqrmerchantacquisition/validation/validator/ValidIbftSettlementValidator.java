package com.uttarabank.bqrmerchantacquisition.validation.validator;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.validation.annotation.ValidIbftSettlement;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Cross-field Validator for IBFT settlement fields (bankName, bankBranch, routingNo).
 * Enforces non-blank IBFT fields when paymentMethod is IBFT (case-insensitive).
 */
public class ValidIbftSettlementValidator implements ConstraintValidator<ValidIbftSettlement, ApplicationFormDto> {

    @Override
    public boolean isValid(ApplicationFormDto form, ConstraintValidatorContext context) {
        if (form == null) {
            return true;
        }

        String paymentMethod = form.getPaymentMethod();
        if (paymentMethod == null || !"IBFT".equalsIgnoreCase(paymentMethod.trim())) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (isBlank(form.getBankName())) {
            context.buildConstraintViolationWithTemplate("Bank Name is required for IBFT settlement")
                    .addPropertyNode("bankName")
                    .addConstraintViolation();
            valid = false;
        }

        if (isBlank(form.getBankBranch())) {
            context.buildConstraintViolationWithTemplate("Branch Name is required for IBFT settlement")
                    .addPropertyNode("bankBranch")
                    .addConstraintViolation();
            valid = false;
        }

        if (isBlank(form.getRoutingNo())) {
            context.buildConstraintViolationWithTemplate("Routing No is required for IBFT settlement")
                    .addPropertyNode("routingNo")
                    .addConstraintViolation();
            valid = false;
        }

        return valid;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
