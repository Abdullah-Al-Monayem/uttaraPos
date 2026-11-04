package com.uttarabank.bqrmerchantacquisition.validation.annotation;

import com.uttarabank.bqrmerchantacquisition.validation.validator.MccCodeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates Merchant Category Code (MCC).
 * Must be exactly 4 digits.
 */
@Documented
@Constraint(validatedBy = MccCodeValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface MccCode {

    String message() default "MCC must be exactly 4 digits (e.g. 5411)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
