package com.comprog2.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.comprog2.main.ApplicationContext;
import com.comprog2.model.Employee;
import com.comprog2.util.DialogUtils;

public class EmployeeDashboardPanel extends JPanel {

    private final AppFrame appFrame;
    private final ApplicationContext context;

    private final JTextField employeeNumberField;
    private final JTextField nameField;
    private final JTextField birthdayField;
    private final JTextField hourlyRateField;
    private final JTextField payCoverageField;

    private final JButton showComputationButton;

    private Employee selectedEmployee;

    public EmployeeDashboardPanel(
            AppFrame appFrame,
            ApplicationContext context) {

        this.appFrame = appFrame;
        this.context = context;

        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Logged in as Employee");
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(
                BorderFactory.createTitledBorder("EMPLOYEE DETAILS")
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        employeeNumberField = createReadOnlyField();
        nameField = createReadOnlyField();
        birthdayField = createReadOnlyField();
        hourlyRateField = createReadOnlyField();
        payCoverageField = createReadOnlyField();

        payCoverageField.setText("June - December 2024");

        addRow(form, gbc, 0, "Employee Number:", employeeNumberField);
        addRow(form, gbc, 1, "Name:", nameField);
        addRow(form, gbc, 2, "Birthday:", birthdayField);
        addRow(form, gbc, 3, "Hourly Rate:", hourlyRateField);
        addRow(form, gbc, 4, "Pay Coverage:", payCoverageField);

        add(form, BorderLayout.CENTER);

        showComputationButton = new JButton("Show Computation");
        showComputationButton.setEnabled(false);
        showComputationButton.addActionListener(
                event -> showPayrollComputation()
        );

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(
                event -> appFrame.logout()
        );

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(showComputationButton);
        footer.add(logoutButton);

        add(footer, BorderLayout.SOUTH);
    }

    public void loadEmployee(String employeeNumber) {

        Employee employee = context
                .getEmployeeController()
                .findByEmpNo(employeeNumber);

        if (employee == null) {
            DialogUtils.showError(
                    this,
                    "Employee number not found.",
                    "Lookup Failed"
            );

            clearScreen();
            return;
        }

        selectedEmployee = employee;

        employeeNumberField.setText(employee.getEmpNo());

        nameField.setText(
                employee.getLastName() + ", " +
                employee.getFirstName()
        );

        birthdayField.setText(employee.getBirthday());

        hourlyRateField.setText(
                String.format("%.2f", employee.getHourlyRate())
        );

        showComputationButton.setEnabled(true);
    }

    private void showPayrollComputation() {

        if (selectedEmployee == null) {
            return;
        }

        PayrollComputationDialog dialog =
                new PayrollComputationDialog(
                        appFrame,
                        selectedEmployee,
                        context.getAttendanceRecords()
                );

        dialog.setVisible(true);
    }

    public void clearScreen() {
        selectedEmployee = null;
        employeeNumberField.setText("");
        nameField.setText("");
        birthdayField.setText("");
        hourlyRateField.setText("");
        payCoverageField.setText("June - December 2024");
        showComputationButton.setEnabled(false);
    }

    private JTextField createReadOnlyField() {
        JTextField field = new JTextField(22);
        field.setEditable(false);
        return field;
    }

    private void addRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JTextField field) {

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }
    
}