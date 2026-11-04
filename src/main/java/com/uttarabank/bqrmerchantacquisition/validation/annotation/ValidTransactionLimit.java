package com.uttarabank.bqrmerchantacquisition.validation.annotation;

import com.uttarabank.bqrmerchantacquisition.validation.validator.ValidTransactionLimitValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Cross-field validation for Transaction Limits.
 * Ensures Daily Limit does not exceed Monthly Limit.
 */
@Documented
@Constraint(validatedBy = ValidTransactionLimitValidator.class)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTransactionLimit {

    String message() default "Daily limit cannot exceed monthly limit";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
