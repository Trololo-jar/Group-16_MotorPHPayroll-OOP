package com.comprog2.util;

/**
 * Reusable input validation helpers.
 */
public final class ValidationUtils {

    private static final String EMPLOYEE_ID_REGEX = "\\d+";
    private static final String NAME_REGEX = "[A-Za-z]+(?:[ '\\-][A-Za-z]+)*";

    private ValidationUtils() {
        // Utility class: prevent instantiation.
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static void requireNonBlank(String text, String fieldName) {
        if (isBlank(text)) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    public static boolean isValidEmployeeId(String empNo) {
        return empNo != null && empNo.matches(EMPLOYEE_ID_REGEX);
    }

    public static boolean isDigitsOnly(String value) {
        return value != null && value.matches(EMPLOYEE_ID_REGEX);
    }

    public static boolean isValidName(String value) {
        String normalized = normalizeText(value);
        return !normalized.isEmpty() && normalized.matches(NAME_REGEX);
    }

    public static boolean isValidPositiveAmount(String value) {
        if (isBlank(value)) {
            return false;
        }
        try {
            double amount = Double.parseDouble(value);
            return amount > 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static String normalizeText(String text) {
        return text == null ? "" : text.trim();
    }
}
