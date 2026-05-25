package com.comprog2.service;

import com.comprog2.controller.PayrollController;
import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

import java.time.YearMonth;
import java.util.List;

import static com.comprog2.main.MotorphPayrollSystem.YEAR;

// Builds payroll report text so the GUI stays focused on UI work.
public class PayrollReportService {

    private static final String[] MONTH_NAMES = {
            "", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private final List<Attendance> attendanceRecords;

    // Receives attendance data once, then reuses it for report generation.
    public PayrollReportService(List<Attendance> attendanceRecords) {
        this.attendanceRecords = attendanceRecords;
    }

    // Builds one employee's payroll report from June to December.
    public String buildPayrollReport(Employee emp) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Payroll report for %s, %s (Employee #%s)\n",
                emp.getLastName(), emp.getFirstName(), emp.getEmpNo()));
        sb.append(String.format("Birthday: %s\n", emp.getBirthday()));
        sb.append(String.format("Hourly Rate: %.2f\n", emp.getHourlyRate()));
        sb.append("\n");

        for (int month = 6; month <= 12; month++) {
            appendMonthlySection(sb, emp, month);
        }

        return sb.toString();
    }

    // Appends one month payroll breakdown to the current report output.
    private void appendMonthlySection(StringBuilder sb, Employee emp, int month) {
        String monthName = MONTH_NAMES[month];
        int monthDays = YearMonth.of(YEAR, month).lengthOfMonth();
        double[] hours = PayrollController.getAttendance(emp.getEmpNo(), attendanceRecords, month);
        double firstHalf = hours[0];
        double secondHalf = hours[1];

        double gross1 = firstHalf * emp.getHourlyRate();
        double gross2 = secondHalf * emp.getHourlyRate();
        double monthlyGross = gross1 + gross2;

        double sss = PayrollController.computeSSS(monthlyGross);
        double philhealth = PayrollController.computePhilHealth(monthlyGross);
        double pagibig = PayrollController.computePagIbig(monthlyGross);
        double tax = PayrollController.computeWithholdingTax(monthlyGross);
        double totalDeductions = sss + philhealth + pagibig + tax;

        sb.append(String.format("================ %s ================\n", monthName));
        sb.append(String.format("Cutoff 1 (%s 1-15): Hours=%.2f, Gross=%.2f\n", monthName, firstHalf, gross1));
        sb.append(String.format("Cutoff 2 (%s 16-%d): Hours=%.2f, Gross=%.2f\n", monthName, monthDays, secondHalf, gross2));
        sb.append("Deductions:\n");
        sb.append(String.format("  SSS: %.2f\n", sss));
        sb.append(String.format("  PhilHealth: %.2f\n", philhealth));
        sb.append(String.format("  Pag-IBIG: %.2f\n", pagibig));
        sb.append(String.format("  Tax: %.2f\n", tax));
        sb.append(String.format("  Total: %.2f\n", totalDeductions));
        sb.append(String.format("Net cutoff 1: %.2f\n", gross1));
        sb.append(String.format("Net cutoff 2: %.2f\n", Math.max(0, gross2 - totalDeductions)));
        sb.append("\n");
    }
}
