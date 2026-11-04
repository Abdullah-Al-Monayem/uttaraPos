package com.uttarabank.bqrmerchantacquisition.validation.annotation;

import com.uttarabank.bqrmerchantacquisition.validation.validator.SettlementAccountNumberValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates Settlement Account Number.
 * Dedicated validator configured for banking account numbers.
 */
@Documented
@Constraint(validatedBy = SettlementAccountNumberValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface SettlementAccountNumber {

    String message() default "Settlement account number must be numeric and between 8 to 17 digits";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
