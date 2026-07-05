package com.comprog2.controller;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;
import com.comprog2.service.SalaryComputationModule;
import com.comprog2.service.SalaryComputationModule.SalaryComputationResult;


/**
 * Feature 5: Payroll Summary Controller.
 * ------------------------------------------------------------------
 * Reuses SalaryComputationModule (Feature 3) to compute company wide
 * payroll totals w/o duplicating any computation logic
 */

public class PayrollSummaryController{

    /**
    * Used as the return type of generatePayrollSummary() so that the GUI
    * Fields are final to prevent modification after computation
    *
    * Note: possible refactor to have a separate class model under com.comprog2.model
    * if reused across multiple controllers
    */
    public static class PayrollSummary {

        private final int totalEmployees;
        private final double totalGross;
        private final double totalDeductions;
        private final double averageNetPay;

        public PayrollSummary(int totalEmployees,
                double totalGross,
                double totalDeductions,
                double averageNetPay) {
            this.totalEmployees    = totalEmployees;
            this.totalGross        = totalGross;
            this.totalDeductions   = totalDeductions;
            this.averageNetPay     = averageNetPay;
        }

        public int    getTotalEmployees()  { return totalEmployees;  }
        public double getTotalGross()      { return totalGross;       }
        public double getTotalDeductions() { return totalDeductions;  }
        public double getAverageNetPay()   { return averageNetPay;    }
    }

    /**
     * This should generate the company wide payroll summary
     * Reuses SalaryComputationModule.computeSalary() for each
     * employee so all computation logic is in one place.
     *
     * @param employees the full employee list loaded from CSV
     * @param attendanceRecords the full attendance list loaded from CSV
     * @return a PayrollSummary object, or null, checking, if the employee list is empty
     */
    
    public static PayrollSummary generatePayrollSummary(
            List<Employee> employees,
            List<Attendance> attendanceRecords) {
        
        if (employees == null || employees.isEmpty()) {
            return null;
        }
        
        // list.size() per spec
        int    totalEmployees  = employees.size();   
        double totalGross      = 0;
        double totalDeductions = 0;
        double totalNet        = 0;
        
        for (Employee emp : employees) {

            // Reuse Feature 3 computation, no logic duplicated here
            SalaryComputationResult result =
                    SalaryComputationModule.computeSalary(emp, attendanceRecords);

            totalGross      += result.getTotalGross();
            totalDeductions += result.getTotalDeductions();
            totalNet        += result.getTotalNet();
        }

        double averageNetPay = totalNet / totalEmployees;

        return new PayrollSummary(totalEmployees, 
                        totalGross, 
                        totalDeductions, 
                        averageNetPay);
    }
    
    public static String formatSummaryMessage(PayrollSummary summary) {

        return String.format(
        "====== MOTORPH PAYROLL SUMMARY ======%n" +
        "Pay Coverage : June – December 2024%n" +
        "-------------------------------------%n" +
        "Total Employees : %d%n" +
        "-------------------------------------%n" +
        "Total Gross Pay : PHP %,.2f%n" +
        "Total Deductions : PHP %,.2f%n" +
        "-------------------------------------%n" +
        "Average Net Pay : PHP %,.2f%n" +
        "=====================================",
        summary.getTotalEmployees(),
        summary.getTotalGross(),
        summary.getTotalDeductions(),
        summary.getAverageNetPay()
        );
    }
    
    /** Added feature to export summary of payroll to csv file
     *
     * @param summary  the computed PayrollSummary
     * @param filePath the output file path (sample "PayrollSummary.csv")
     * @return true if export succeeded, false otherwise
    */
    public static boolean exportSummaryToCSV(PayrollSummary summary, String filePath) {
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath)))) {
            writer.println("Metric,Value");
            writer.println("Pay Coverage,June - December 2024");
            writer.println("Total Employees," + summary.getTotalEmployees());
            writer.printf("Total Gross Pay,%.2f%n", summary.getTotalGross());
            writer.printf("Total Deductions,%.2f%n", summary.getTotalDeductions());
            writer.printf("Average Net Pay,%.2f%n", summary.getAverageNetPay());
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
