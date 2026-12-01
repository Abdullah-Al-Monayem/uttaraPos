package com.uttarabank.bqrmerchantacquisition.validation.annotation;

import com.uttarabank.bqrmerchantacquisition.validation.validator.ValidIbftSettlementValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Cross-field validation for IBFT settlement details.
 * Requires bank name, branch name, and routing number when paymentMethod is IBFT.
 */
@Documented
@Constraint(validatedBy = ValidIbftSettlementValidator.class)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIbftSettlement {

    String message() default "IBFT Bank Name, Branch Name, and Routing No are required when Payment Method is IBFT";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
