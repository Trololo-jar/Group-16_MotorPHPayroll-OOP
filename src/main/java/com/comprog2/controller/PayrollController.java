package com.comprog2.controller;

import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

import java.time.Duration;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;

import static com.comprog2.main.MotorphPayrollSystem.YEAR;

/**
 * Handles payroll-related computations and console payroll output.
 */
public class PayrollController {

    /**
     * Computes payable hours for one attendance record.
     *
     * Current rules implemented by this method:
     * 1) Logout after 17:00 is capped to 17:00.
     * 2) Logout before login is treated as invalid and returns 0 hours.
     * 3) A 60-minute break is deducted when worked time is more than 60 minutes.
     * 4) If login is on or before 08:10, this method returns a full 8.0 hours.
     * 5) Otherwise, computed hours are capped at 8.0.
     */
    public static double computeHours(LocalTime login, LocalTime logout) {
        LocalTime graceTime = LocalTime.of(8, 10);
        LocalTime cutoffTime = LocalTime.of(17, 0);

        if (logout.isAfter(cutoffTime)) {
            logout = cutoffTime;
        }

        if (logout.isBefore(login)) {
            return 0;
        }

        long minutesWorked = Duration.between(login, logout).toMinutes();

        if (minutesWorked > 60) {
            minutesWorked -= 60;
        } else {
            minutesWorked = 0;
        }

        if (!login.isAfter(graceTime)) {
            return 8.0;
        }

        return Math.min(minutesWorked / 60.0, 8.0);
    }

    /**
     * Computes SSS contribution from the amount passed by the caller.
     */
    public static double computeSSS(double grossSalary) {
        double baseContribution = 135.0;
        double increment = 22.5;
        double salaryStep = 500.0;
        double startingSalary = 3250.0;
        double maxContribution = 1125.0;

        if (grossSalary < startingSalary) {
            return baseContribution;
        }

        int n = (int) ((grossSalary - startingSalary) / salaryStep) + 1;
        return Math.min(baseContribution + increment * n, maxContribution);
    }

    /**
     * Computes employee share of PhilHealth contribution.
     */
    public static double computePhilHealth(double grossSalary) {
        double premium = grossSalary * 0.03;
        if (grossSalary <= 10000) {
            premium = 300;
        } else if (grossSalary >= 60000) {
            premium = 1800;
        }
        return premium / 2;
    }

    /**
     * Computes Pag-IBIG contribution with a 100 PHP cap.
     */
    public static double computePagIbig(double grossSalary) {
        double contribution;
        if (grossSalary <= 1500) {
            contribution = grossSalary * 0.01;
        } else {
            contribution = grossSalary * 0.02;
        }
        return Math.min(contribution, 100);
    }

    /**
     * Computes withholding tax using bracket rules on the amount passed in.
     *
     * Note: In current usage, callers pass monthly gross income directly.
     */
    public static double computeWithholdingTax(double taxableIncome) {
        if (taxableIncome <= 20832) {
            return 0;
        } else if (taxableIncome <= 33332) {
            return (taxableIncome - 20833) * 0.20;
        } else if (taxableIncome <= 66666) {
            return 2500 + ((taxableIncome - 33333) * 0.25);
        } else if (taxableIncome <= 166666) {
            return 10833 + ((taxableIncome - 66667) * 0.30);
        } else if (taxableIncome <= 666666) {
            return 40833.33 + ((taxableIncome - 166667) * 0.32);
        } else {
            return 200833.33 + ((taxableIncome - 666667) * 0.35);
        }
    }

    /**
     * Returns total hours for two payroll cutoffs in a given month:
     * index 0 = days 1-15, index 1 = days 16-end.
     */
    public static double[] getAttendance(String empNo, List<Attendance> records, int month) {
        double firstHalf = 0;
        double secondHalf = 0;

        for (Attendance rec : records) {
            if (!rec.getEmpNo().equals(empNo)) {
                continue;
            }
            if (rec.getYear() != YEAR || rec.getMonth() != month) {
                continue;
            }

            double hours = computeHours(rec.getLogin(), rec.getLogout());
            if (rec.getDay() <= 15) {
                firstHalf += hours;
            } else {
                secondHalf += hours;
            }
        }

        return new double[]{firstHalf, secondHalf};
    }

    /**
     * Prints payroll details for one employee for one month.
     */
    public static void displayPayroll(
            String empNo,
            String lastName,
            String firstName,
            String birthday,
            double firstHalf,
            double secondHalf,
            double hourlyRate,
            String monthName,
            int monthDays) {

        double gross1 = firstHalf * hourlyRate;
        double gross2 = secondHalf * hourlyRate;
        double monthlyGross = gross1 + gross2;

        double sss = computeSSS(monthlyGross);
        double phil = computePhilHealth(monthlyGross);
        double pagibig = computePagIbig(monthlyGross);
        double tax = computeWithholdingTax(monthlyGross);

        double totalDeductions = sss + phil + pagibig + tax;
        double net1 = gross1;
        double net2 = gross2 - totalDeductions;

        System.out.println("\n================ " + monthName + " ================");
        System.out.println("Employee No.: " + empNo);
        System.out.println("Employee: " + lastName + ", " + firstName);
        System.out.println("Birthday: " + birthday);
        System.out.println("\n===== Cutoff Date: " + monthName + " 1 to 15 =====");
        System.out.println("Total Hours Worked: " + firstHalf);
        System.out.println("Gross Salary: " + gross1);
        System.out.println("Net Salary: " + net1);
        System.out.println("\n==== Cutoff Date: " + monthName + " 16 to " + monthDays + " ====");
        System.out.println("Total Hours Worked: " + secondHalf);
        System.out.println("Gross Salary: " + gross2);
        System.out.println("Deductions");
        System.out.println("    SSS: " + sss);
        System.out.println("    PhilHealth: " + phil);
        System.out.println("    Pag-IBIG: " + pagibig);
        System.out.println("    Tax: " + tax);
        System.out.println("    Total Deductions: " + totalDeductions);
        System.out.println("Net Salary: " + net2);
    }

    /**
     * Processes console payroll output for one employee from June to December.
     */
    public static void processPayrollForEmployee(Employee emp, List<Attendance> records) {
        String empNo = emp.getEmpNo();
        String lastName = emp.getLastName();
        String firstName = emp.getFirstName();
        String birthday = emp.getBirthday();
        double hourlyRate = emp.getHourlyRate();

        for (int month = 6; month <= 12; month++) {
            String monthName = switch (month) {
                case 6 -> "June";
                case 7 -> "July";
                case 8 -> "August";
                case 9 -> "September";
                case 10 -> "October";
                case 11 -> "November";
                case 12 -> "December";
                default -> "Month " + month;
            };

            int monthDays = YearMonth.of(YEAR, month).lengthOfMonth();
            double[] hours = getAttendance(empNo, records, month);

            displayPayroll(empNo, lastName, firstName, birthday,
                    hours[0], hours[1], hourlyRate, monthName, monthDays);
        }
    }

    /**
     * Processes console payroll output for all employees.
     */
    public static void processPayrollForAllEmployees(List<Employee> employees, List<Attendance> records) {
        for (Employee emp : employees) {
            processPayrollForEmployee(emp, records);
        }
    }
}
