package com.comprog2.service;

import java.util.Arrays;
import java.util.List;

import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

/**
 * Salary computation utilities for employee payroll outputs.
 */
public class SalaryComputationModule {

    public static final int START_MONTH = 6;
    public static final int MONTH_PERIODS = 7;

    public static double[] computeMonthlyHours(String empNo, List<Attendance> attendanceRecords) {
        double[] hoursByMonth = new double[MONTH_PERIODS];
        for (Attendance record : attendanceRecords) {
            if (!empNo.equals(record.getEmpNo())) {
                continue;
            }
            int index = record.getMonth() - START_MONTH;
            if (index >= 0 && index < MONTH_PERIODS) {
                double dailyHours = record.getLogout().getHour() + record.getLogout().getMinute() / 60.0
                        - record.getLogin().getHour() - record.getLogin().getMinute() / 60.0;
                hoursByMonth[index] += Math.max(0, dailyHours);
            }
        }
        return hoursByMonth;
    }

    public static double[] computeGrossPay(double hourlyRate, double[] monthlyHours) {
        double[] monthlyGross = new double[monthlyHours.length];
        for (int i = 0; i < monthlyHours.length; i++) {
            monthlyGross[i] = monthlyHours[i] * hourlyRate;
        }
        return monthlyGross;
    }

    public static double[] computeDeductions(double[] monthlyGross) {
        double[] monthlyDeductions = new double[monthlyGross.length];
        for (int i = 0; i < monthlyGross.length; i++) {
            DeductionCalculator.DeductionBreakdown breakdown = DeductionCalculator.computeDeductions(monthlyGross[i]);
            monthlyDeductions[i] = breakdown.getTotal();
        }
        return monthlyDeductions;
    }

    public static double[] computeNetPay(double[] grossPay, double[] deductions) {
        double[] monthlyNet = new double[grossPay.length];
        for (int i = 0; i < grossPay.length; i++) {
            monthlyNet[i] = Math.max(0, grossPay[i] - deductions[i]);
        }
        return monthlyNet;
    }

    public static double total(double[] array) {
        return Arrays.stream(array).sum();
    }

    public static SalaryComputationResult computeSalary(Employee employee, List<Attendance> attendanceRecords) {
        double[] hours = computeMonthlyHours(employee.getEmpNo(), attendanceRecords);
        double[] gross = computeGrossPay(employee.getHourlyRate(), hours);
        double[] deductions = computeDeductions(gross);
        double[] net = computeNetPay(gross, deductions);
        return new SalaryComputationResult(employee, hours, gross, deductions, net);
    }

    public static class SalaryComputationResult {
        private final Employee employee;
        private final double[] monthlyHours;
        private final double[] monthlyGross;
        private final double[] monthlyDeductions;
        private final double[] monthlyNet;

        public SalaryComputationResult(Employee employee,
                                       double[] monthlyHours,
                                       double[] monthlyGross,
                                       double[] monthlyDeductions,
                                       double[] monthlyNet) {
            this.employee = employee;
            this.monthlyHours = monthlyHours;
            this.monthlyGross = monthlyGross;
            this.monthlyDeductions = monthlyDeductions;
            this.monthlyNet = monthlyNet;
        }

        public Employee getEmployee() {
            return employee;
        }

        public double[] getMonthlyHours() {
            return monthlyHours;
        }

        public double[] getMonthlyGross() {
            return monthlyGross;
        }

        public double[] getMonthlyDeductions() {
            return monthlyDeductions;
        }

        public double[] getMonthlyNet() {
            return monthlyNet;
        }

        public double getTotalGross() {
            return total(monthlyGross);
        }

        public double getTotalDeductions() {
            return total(monthlyDeductions);
        }

        public double getTotalNet() {
            return total(monthlyNet);
        }
    }
}
