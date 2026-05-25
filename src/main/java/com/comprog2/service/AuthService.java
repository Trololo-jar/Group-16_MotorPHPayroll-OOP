package com.comprog2.service;

// Handles simple login checks for known users.
public class AuthService {

    private static final String PASSWORD = "12345";

    // Returns the matching role when credentials are correct, otherwise null.
    public UserRole authenticate(String username, String password) {
        if ("employee".equals(username) && PASSWORD.equals(password)) {
            return UserRole.EMPLOYEE;
        }
        if ("payroll_staff".equals(username) && PASSWORD.equals(password)) {
            return UserRole.PAYROLL_STAFF;
        }
        return null;
    }
}
