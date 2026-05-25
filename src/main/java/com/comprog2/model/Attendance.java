package com.comprog2.model;

// Import LocalTime for login and logout time will refactor usage later
import java.time.LocalTime;

// Attendance class stores employee attendance data will refactor later
public class Attendance {

    // Employee attendance information used in MotorphPayrollSystem
    private String empNo;
    private int month;
    private int day;
    private int year;

    // Time in and time out used in getAttendance()
    private LocalTime login;
    private LocalTime logout;

    // Constructor only
    // Used to create Attendance objects
    public Attendance(String empNo, int month, int day, int year,
                      LocalTime login, LocalTime logout) {

        this.empNo = empNo;
        this.month = month;
        this.day = day;
        this.year = year;
        this.login = login;
        this.logout = logout;
    }

    // Getter for employee number used in getAttendance()
    public String getEmpNo() {
        return empNo;
    }

    // Getter for month used in getAttendance()
    public int getMonth() {
        return month;
    }

    // Getter for day used in getAttendance()
    public int getDay() {
        return day;
    }

    // Getter for year   used in getAttendance()
    public int getYear() {
        return year;
    }

    // Getter for login time used in getAttendance()
    public LocalTime getLogin() {
        return login;
    }

    // Getter for logout time used in getAttendance()
    public LocalTime getLogout() {
        return logout;
    }
}
