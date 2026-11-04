package com.uttarabank.bqrmerchantacquisition.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ErrorMessageUtil {

    private static final Logger log = LoggerFactory.getLogger(ErrorMessageUtil.class);

    public static String toUserFriendlyMessage(Throwable throwable) {
        if (throwable == null) {
            return "An unexpected error occurred. Please try again.";
        }

        // Log actual technical stacktrace internally for developers/admins
        log.error("Application processing error: ", throwable);

        // Check if it's explicitly a BusinessException or ResourceNotFoundException
        if (throwable instanceof BusinessException || throwable instanceof ResourceNotFoundException) {
            return throwable.getMessage();
        }

        // Search root cause chain for specific database/system errors
        Throwable current = throwable;
        StringBuilder fullDetails = new StringBuilder();
        while (current != null) {
            if (current.getMessage() != null) {
                fullDetails.append(" ").append(current.getMessage());
            }
            if (current instanceof BusinessException || current instanceof ResourceNotFoundException) {
                return current.getMessage();
            }
            current = current.getCause();
        }

        String msg = fullDetails.toString().toLowerCase();

        // 1. Arithmetic / Numeric Overflow (e.g. number too large for SQL Server column)
        if (msg.contains("arithmetic overflow") || msg.contains("numeric overflow") || msg.contains("converting numeric to data type numeric")) {
            return "The entered amount or rate exceeds the allowed maximum limit. Please verify that Daily Limit, Monthly Limit, and MDR rates are entered correctly.";
        }

        // 2. Duplicate Key / Unique Constraint Violation
        if (msg.contains("duplicate key") || msg.contains("unique constraint") || msg.contains("unique index") || msg.contains("primary key constraint")) {
            return "An application with this Application Number or Settlement Account already exists in the system.";
        }

        // 3. String Truncation / Data too long
        if (msg.contains("string or binary data would be truncated") || msg.contains("data too long") || msg.contains("value too large")) {
            return "One or more input values are too long for the allowed field limits. Please shorten the text and try again.";
        }

        // 4. Missing / Null value constraint
        if (msg.contains("cannot insert the value null") || msg.contains("column does not allow nulls")) {
            return "Please make sure all required fields marked with (*) are filled properly before submitting.";
        }

        // 5. Foreign Key / Reference Constraint
        if (msg.contains("foreign key constraint") || msg.contains("reference constraint")) {
            return "Associated Branch or User information could not be verified. Please select a valid branch.";
        }

        // 6. SQL Server Check Constraint
        if (msg.contains("check constraint") || msg.contains("ck_bqr_apps_status")) {
            return "The application status or submitted data does not meet workflow validation rules.";
        }

        // 7. Database Connection / Timeout Error
        if (msg.contains("connection refused") || msg.contains("timeout") || msg.contains("communication link failure") || msg.contains("could not open connection")) {
            return "Database connection is temporarily unavailable. Please check your network and try again.";
        }

        // Fallback user-friendly message
        return "Unable to save application. Please verify all information and numeric values, then try again.";
    }
}
