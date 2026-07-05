package com.comprog2.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidationUtilsTest {

    @Test
    void rejectsNamesWithDigitsAndSpecialCharacters() {
        assertFalse(ValidationUtils.isValidName("John123"));
        assertFalse(ValidationUtils.isValidName("!!##$$#4"));
        assertFalse(ValidationUtils.isValidName("O'Connor"));
        assertTrue(ValidationUtils.isValidName("John"));
        assertTrue(ValidationUtils.isValidName("Mary Jane"));
    }

    @Test
    void validatesEmployeeNumbersAndRates() {
        assertTrue(ValidationUtils.isValidEmployeeId("1001"));
        assertFalse(ValidationUtils.isValidEmployeeId("12A"));
        assertTrue(ValidationUtils.isValidPositiveAmount("125.50"));
        assertFalse(ValidationUtils.isValidPositiveAmount("0"));
        assertFalse(ValidationUtils.isValidPositiveAmount("-5"));
    }
}
