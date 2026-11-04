package com.uttarabank.bqrmerchantacquisition.validation;

import com.uttarabank.bqrmerchantacquisition.util.PasswordPolicyValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordPolicyValidatorTest {

    @Test
    void testValidPassword() {
        PasswordPolicyValidator.ValidationResult result = PasswordPolicyValidator.validate("Bank@1234");
        assertTrue(result.isValid());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void testShortPassword() {
        PasswordPolicyValidator.ValidationResult result = PasswordPolicyValidator.validate("Ab1@");
        assertFalse(result.isValid());
        assertTrue(result.getErrorMessage().contains("at least 8 characters"));
    }

    @Test
    void testMissingUppercase() {
        PasswordPolicyValidator.ValidationResult result = PasswordPolicyValidator.validate("bank@1234");
        assertFalse(result.isValid());
        assertTrue(result.getErrorMessage().contains("uppercase letter"));
    }

    @Test
    void testMissingLowercase() {
        PasswordPolicyValidator.ValidationResult result = PasswordPolicyValidator.validate("BANK@1234");
        assertFalse(result.isValid());
        assertTrue(result.getErrorMessage().contains("lowercase letter"));
    }

    @Test
    void testMissingNumber() {
        PasswordPolicyValidator.ValidationResult result = PasswordPolicyValidator.validate("Bank@pass");
        assertFalse(result.isValid());
        assertTrue(result.getErrorMessage().contains("number"));
    }

    @Test
    void testMissingSpecialChar() {
        PasswordPolicyValidator.ValidationResult result = PasswordPolicyValidator.validate("Bank12345");
        assertFalse(result.isValid());
        assertTrue(result.getErrorMessage().contains("special character"));
    }
}
