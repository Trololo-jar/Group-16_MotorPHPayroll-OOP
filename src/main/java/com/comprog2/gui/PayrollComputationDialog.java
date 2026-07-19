package com.comprog2.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;
import com.comprog2.service.SalaryComputationModule;
import com.comprog2.service.SalaryComputationModule.SalaryComputationResult;

public class PayrollComputationDialog extends JDialog {

    public PayrollComputationDialog(
            Frame owner,
            Employee employee,
            List<Attendance> attendanceRecords) {

        super(owner, "Payroll Computation", true);

        setLayout(new BorderLayout(0, 8));
        setSize(760, 560);
        setLocationRelativeTo(owner);

        JTextArea outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(
                new Font(Font.MONOSPACED, Font.PLAIN, 13)
        );

        SalaryComputationResult result =
                SalaryComputationModule.computeSalary(
                        employee,
                        attendanceRecords
                );

        outputArea.setText(buildReport(result));

        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(event -> dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(closeButton);

        add(footer, BorderLayout.SOUTH);
    }

    private String buildReport(SalaryComputationResult result) {

        Employee employee = result.getEmployee();

        return String.format(
                "Employee Number: %s%n" +
                "Employee Name: %s, %s%n" +
                "Total Gross: PHP %,.2f%n" +
                "Total Deductions: PHP %,.2f%n" +
                "Total Net: PHP %,.2f%n",
                employee.getEmpNo(),
                employee.getLastName(),
                employee.getFirstName(),
                result.getTotalGross(),
                result.getTotalDeductions(),
                result.getTotalNet()
        );
    }
    
}