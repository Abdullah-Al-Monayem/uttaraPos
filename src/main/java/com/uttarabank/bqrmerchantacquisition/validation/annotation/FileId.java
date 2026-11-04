package com.uttarabank.bqrmerchantacquisition.validation.annotation;

import com.uttarabank.bqrmerchantacquisition.validation.validator.FileIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates POS Export / File ID format.
 * Format: QRYYYYMMDD01 (e.g. QR2026082301).
 */
@Documented
@Constraint(validatedBy = FileIdValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface FileId {

    String message() default "File ID must follow the format QRYYYYMMDD01 (e.g. QR2026082301)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
