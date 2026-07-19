package com.comprog2.service;

import java.util.Arrays;

import com.comprog2.model.UserRole;

public class AuthenticationService {

    private static final String EMPLOYEE_USERNAME = "employee";
    private static final String PAYROLL_USERNAME = "payroll_staff";

    private static final char[] DEFAULT_PASSWORD = {
            '1', '2', '3', '4', '5'
    };

    public UserRole authenticate(String username, char[] password) {
        if (username == null || password == null) {
            return null;
        }

        if (!Arrays.equals(password, DEFAULT_PASSWORD)) {
            return null;
        }

        if (EMPLOYEE_USERNAME.equals(username)) {
            return UserRole.EMPLOYEE;
        }

        if (PAYROLL_USERNAME.equals(username)) {
            return UserRole.PAYROLL_STAFF;
        }
        return null;
    }
}
