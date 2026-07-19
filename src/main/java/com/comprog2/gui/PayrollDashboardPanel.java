package com.comprog2.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;

import com.comprog2.controller.EmployeeController;
import com.comprog2.controller.PayrollController;
import com.comprog2.controller.PayrollSummaryController;
import com.comprog2.filehandler.CSVHandler;
import com.comprog2.main.ApplicationContext;
import static com.comprog2.main.MotorphPayrollSystem.EMP_FILE;
import static com.comprog2.main.MotorphPayrollSystem.YEAR;
import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;
import com.comprog2.service.SalaryComputationModule;
import com.comprog2.util.DialogUtils;
import com.comprog2.util.ValidationUtils;

public class PayrollDashboardPanel extends JPanel {

    private static final String[] MONTH_NAMES = {
            "", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private final AppFrame appFrame;
    private final EmployeeController employeeController;
    private final List<Employee> employees;
    private final List<Attendance> attendanceRecords;

    private CardLayout payrollModeLayout;
    private JPanel payrollModeContent;
    private JTextField empNoFieldPayroll;
    private JTextField empNameFieldPayroll;
    private JTextField payCoverageFieldPayroll;
    private JLabel payrollStatusLabel;
    private JTextArea outputAreaPayroll;
    private JTextArea allOutputAreaPayroll;

    public PayrollDashboardPanel(AppFrame appFrame, ApplicationContext context) {
        this.appFrame = appFrame;
        this.employeeController = context.getEmployeeController();
        this.employees = context.getEmployees();
        this.attendanceRecords = context.getAttendanceRecords();
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(new Color(248, 250, 252));

        JLabel title = new JLabel("Payroll Dashboard", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 8));
        JPanel headingPanel = new JPanel(new BorderLayout(0, 4));
        headingPanel.add(title, BorderLayout.WEST);

        JButton createEmployeeButton = new JButton("Create Employee");
        createEmployeeButton.setPreferredSize(new Dimension(150, 34));
        createEmployeeButton.setToolTipText("Create a new employee record.");
        createEmployeeButton.addActionListener(e -> displayCreateEmployeeDialog());
        styleActionButton(createEmployeeButton);

        JPanel headerActionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headingPanel.add(headerActionsPanel, BorderLayout.EAST);
        headerPanel.add(headingPanel, BorderLayout.NORTH);

        payrollStatusLabel = new JLabel("Choose a payroll mode to begin.", SwingConstants.LEFT);
        payrollStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        payrollStatusLabel.setForeground(Color.DARK_GRAY);
        headerPanel.add(payrollStatusLabel, BorderLayout.SOUTH);

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        modePanel.setBorder(BorderFactory.createTitledBorder("Payroll Menu"));
        modePanel.setBackground(Color.WHITE);

        JButton singleEmployeeModeButton = new JButton("Single Employee");
        singleEmployeeModeButton.setToolTipText("Work with one employee at a time.");
        singleEmployeeModeButton.addActionListener(e -> {
            payrollModeLayout.show(payrollModeContent, "single");
            setPayrollStatus("Single employee mode selected.");
        });
        styleActionButton(singleEmployeeModeButton);

        JButton allEmployeesModeButton = new JButton("All Employees");
        allEmployeesModeButton.setToolTipText("Work with the full employee list.");
        allEmployeesModeButton.addActionListener(e -> {
            payrollModeLayout.show(payrollModeContent, "all");
            setPayrollStatus("All employees mode selected.");
        });
        styleActionButton(allEmployeesModeButton);

        modePanel.add(singleEmployeeModeButton);
        modePanel.add(allEmployeesModeButton);
        modePanel.add(createEmployeeButton);

        JPanel topSectionPanel = new JPanel(new BorderLayout(0, 8));
        topSectionPanel.add(headerPanel, BorderLayout.NORTH);
        topSectionPanel.add(modePanel, BorderLayout.SOUTH);
        add(topSectionPanel, BorderLayout.NORTH);

        payrollModeLayout = new CardLayout();
        payrollModeContent = new JPanel(payrollModeLayout);
        payrollModeContent.setBackground(Color.WHITE);

        JPanel singleCard = new JPanel(new BorderLayout(12, 0));
        singleCard.setBackground(Color.WHITE);

        JPanel singleOutputPanel = new JPanel(new BorderLayout(0, 10));
        singleOutputPanel.setBorder(BorderFactory.createTitledBorder("EMPLOYEE DETAILS / PAYROLL OUTPUT"));
        singleOutputPanel.setBackground(Color.WHITE);

        JPanel employeeDetails = new JPanel(new GridBagLayout());
        employeeDetails.setBorder(new EmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        employeeDetails.add(new JLabel("Employee Name:"), gbc);
        gbc.gridx = 1;
        empNameFieldPayroll = new JTextField(18);
        empNameFieldPayroll.setEditable(false);
        employeeDetails.add(empNameFieldPayroll, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        employeeDetails.add(new JLabel("Pay Coverage:"), gbc);
        gbc.gridx = 1;
        payCoverageFieldPayroll = new JTextField(18);
        payCoverageFieldPayroll.setEditable(false);
        payCoverageFieldPayroll.setText("June - December 2024");
        employeeDetails.add(payCoverageFieldPayroll, gbc);

        singleOutputPanel.add(employeeDetails, BorderLayout.NORTH);

        outputAreaPayroll = new JTextArea();
        outputAreaPayroll.setEditable(false);
        outputAreaPayroll.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane singleScroll = new JScrollPane(outputAreaPayroll);
        singleOutputPanel.add(singleScroll, BorderLayout.CENTER);

        JPanel singleControls = new JPanel();
        singleControls.setLayout(new BoxLayout(singleControls, BoxLayout.Y_AXIS));
        singleControls.setBorder(BorderFactory.createTitledBorder("Single Employee Actions"));
        singleControls.setBackground(Color.WHITE);
        singleControls.setPreferredSize(new Dimension(280, 0));

        JPanel employeeNumberPanel = new JPanel();
        employeeNumberPanel.setLayout(new BoxLayout(employeeNumberPanel, BoxLayout.X_AXIS));
        employeeNumberPanel.setBackground(Color.WHITE);
        employeeNumberPanel.setBorder(new EmptyBorder(4, 0, 8, 0));
        JLabel employeeNumberLabel = new JLabel("Employee Number:");
        employeeNumberLabel.setPreferredSize(new Dimension(120, 24));
        employeeNumberPanel.add(employeeNumberLabel);
        empNoFieldPayroll = new JTextField(14);
        empNoFieldPayroll.setToolTipText("Enter a numeric employee ID for payroll processing or record actions.");
        empNoFieldPayroll.addActionListener(e -> displayPayrollEmployeeDetails());
        empNoFieldPayroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        employeeNumberPanel.add(empNoFieldPayroll);
        singleControls.add(employeeNumberPanel);

        JPanel buttonStack = new JPanel();
        buttonStack.setLayout(new BoxLayout(buttonStack, BoxLayout.Y_AXIS));
        buttonStack.setBackground(Color.WHITE);
        buttonStack.setBorder(new EmptyBorder(4, 0, 0, 0));

        JButton singlePayrollButton = new JButton("Compute Salary");
        singlePayrollButton.setToolTipText("Compute salary for the entered employee.");
        singlePayrollButton.addActionListener(e -> displayPayrollForOne());
        styleActionButton(singlePayrollButton);
        buttonStack.add(singlePayrollButton);

        JButton employeeDetailsButton = new JButton("View Employee Details");
        employeeDetailsButton.setToolTipText("Lookup basic employee details by number.");
        employeeDetailsButton.addActionListener(e -> displayPayrollEmployeeDetails());
        styleActionButton(employeeDetailsButton);
        buttonStack.add(employeeDetailsButton);

        JButton updateEmployeeButton = new JButton("Update Employee");
        updateEmployeeButton.setToolTipText("Update an existing employee record.");
        updateEmployeeButton.addActionListener(e -> displayUpdateEmployeeDialog());
        styleActionButton(updateEmployeeButton);
        buttonStack.add(updateEmployeeButton);

        JButton deleteEmployeeButton = new JButton("Delete Employee");
        deleteEmployeeButton.setToolTipText("Remove an employee record.");
        deleteEmployeeButton.addActionListener(e -> displayDeleteEmployeeDialog());
        styleActionButton(deleteEmployeeButton);
        buttonStack.add(deleteEmployeeButton);
        singleControls.add(buttonStack);

        singleCard.add(singleOutputPanel, BorderLayout.CENTER);
        singleCard.add(singleControls, BorderLayout.EAST);

        JPanel allCard = new JPanel(new BorderLayout(12, 0));
        allCard.setBackground(Color.WHITE);

        JPanel allControls = new JPanel();
        allControls.setLayout(new BoxLayout(allControls, BoxLayout.Y_AXIS));
        allControls.setBorder(BorderFactory.createTitledBorder("All Employees Actions"));
        allControls.setBackground(Color.WHITE);
        allControls.setPreferredSize(new Dimension(260, 0));

        JButton viewAllEmployeesButton = new JButton("View Employee Details");
        viewAllEmployeesButton.setToolTipText("Show all employee details in the output area.");
        viewAllEmployeesButton.addActionListener(e -> displayAllEmployeeDetails());
        styleActionButton(viewAllEmployeesButton);
        allControls.add(viewAllEmployeesButton);

        JButton computePayrollButton = new JButton("Compute Payroll");
        computePayrollButton.setToolTipText("Compute payroll for all employees.");
        computePayrollButton.addActionListener(e -> displayPayrollForAll());
        styleActionButton(computePayrollButton);
        allControls.add(computePayrollButton);

        JButton printPayrollButton = new JButton("Print Payroll");
        printPayrollButton.setToolTipText("Open the payroll summary for printing/exporting.");
        printPayrollButton.addActionListener(e -> handlePrintPayroll());
        styleActionButton(printPayrollButton);
        allControls.add(printPayrollButton);

        JPanel allOutputPanel = new JPanel(new BorderLayout(0, 10));
        allOutputPanel.setBorder(BorderFactory.createTitledBorder("ALL EMPLOYEES / PAYROLL OUTPUT"));
        allOutputPanel.setBackground(Color.WHITE);
        allOutputAreaPayroll = new JTextArea();
        allOutputAreaPayroll.setEditable(false);
        allOutputAreaPayroll.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane allScroll = new JScrollPane(allOutputAreaPayroll);
        allOutputPanel.add(allScroll, BorderLayout.CENTER);

        allCard.add(allOutputPanel, BorderLayout.CENTER);
        allCard.add(allControls, BorderLayout.EAST);

        payrollModeContent.add(singleCard, "single");
        payrollModeContent.add(allCard, "all");
        add(payrollModeContent, BorderLayout.CENTER);

        JPanel footerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> appFrame.logout());
        footerActions.add(logoutButton);
        add(footerActions, BorderLayout.SOUTH);

        payrollModeLayout.show(payrollModeContent, "single");
    }
    private void displayPayrollForOne() {
        String empNo = ValidationUtils.normalizeText(empNoFieldPayroll.getText());
        if (!validatePayrollEmployeeNumberInput(empNo)) {
            return;
        }

        Employee emp = employeeController.findByEmpNo(empNo);
        if (emp == null) {
            DialogUtils.showError(this,
                    "Employee number not found.",
                    "Lookup Failed");
            return;
        }

        updatePayrollDetailFields(emp);
        String report = buildPayrollReport(emp);
        if (CSVHandler.saveEmployees(EMP_FILE, employees)) {
            setPayrollStatus("Salary computed and saved for employee " + emp.getEmpNo() + ".");
        } else {
            setPayrollStatus("Salary computed for employee " + emp.getEmpNo() + ". Save failed.");
        }
        setSinglePayrollOutput(report);
    }

    /**
     * Generates payroll reports for all employees and populates the output area.
     */
    private void displayPayrollForAll() {
        // Only payroll_staff can process all employees.
                if (employees.isEmpty()) {
            DialogUtils.showError(this,
                    "No employee data is available.",
                    "Data Error");
            return;
        }

        setPayrollStatus("Payroll processing started for all employees.");
        empNameFieldPayroll.setText("All employees");
        payCoverageFieldPayroll.setText("June - December 2024");
        setAllPayrollOutput("Processing payroll for all employees...\n");

        for (Employee emp : employees) {
            SalaryComputationModule.SalaryComputationResult result =
                    SalaryComputationModule.computeSalary(emp, attendanceRecords);
            emp.setComputedGross(result.getTotalGross());
            emp.setComputedDeductions(result.getTotalDeductions());
            emp.setComputedNet(result.getTotalNet());
        }

        if (CSVHandler.saveEmployees(EMP_FILE, employees)) {
            setPayrollStatus("All employee salaries computed and saved.");
        } else {
            setPayrollStatus("All salaries computed, but save failed.");
        }
        setAllPayrollOutput(buildCombinedPayrollReportForAllEmployees());
    }

    /**
     * Displays reusable basic employee details in the payroll dashboard output area.
     */
    private void displayPayrollEmployeeDetails() {
        String empNo = ValidationUtils.normalizeText(empNoFieldPayroll.getText());
        if (!validatePayrollEmployeeNumberInput(empNo)) {
            return;
        }

        Employee emp = employeeController.findByEmpNo(empNo);
        if (emp == null) {
            DialogUtils.showError(this,
                    "Employee number not found.",
                    "Lookup Failed");
            return;
        }

        updatePayrollDetailFields(emp);
        setPayrollStatus("Showing details for employee " + emp.getEmpNo() + ".");
        setSinglePayrollOutput(buildEmployeeDetails(emp));
    }

    private void displayCreateEmployeeDialog() {
        JTextField empNoField = new JTextField(12);
        JTextField firstNameField = new JTextField(12);
        JTextField lastNameField = new JTextField(12);
        JTextField birthdayField = new JTextField(12);
        JTextField hourlyRateField = new JTextField(12);

        while (true) {
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 6, 6, 6);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(new JLabel("Employee Number:"), gbc);
            gbc.gridx = 1;
            panel.add(empNoField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(new JLabel("First Name:"), gbc);
            gbc.gridx = 1;
            panel.add(firstNameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(new JLabel("Last Name:"), gbc);
            gbc.gridx = 1;
            panel.add(lastNameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            panel.add(new JLabel("Birthday (MM/DD/YYYY):"), gbc);
            gbc.gridx = 1;
            panel.add(birthdayField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            panel.add(new JLabel("Hourly Rate:"), gbc);
            gbc.gridx = 1;
            panel.add(hourlyRateField, gbc);

            int option = JOptionPane.showConfirmDialog(this, panel,
                    "Create Employee", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String empNo = ValidationUtils.normalizeText(empNoField.getText());
            String firstName = ValidationUtils.normalizeText(firstNameField.getText());
            String lastName = ValidationUtils.normalizeText(lastNameField.getText());
            String birthday = ValidationUtils.normalizeText(birthdayField.getText());
            String hourlyRate = ValidationUtils.normalizeText(hourlyRateField.getText());

            if (!validateEmployeeRecordFields(empNo, firstName, lastName, birthday, hourlyRate)) {
                continue;
            }

            if (employeeController.findByEmpNo(empNo) != null) {
                DialogUtils.showError(this,
                        "Employee number already exists. Use Update if you need to change existing records.",
                        "Duplicate Employee");
                continue;
            }

            Employee emp = new Employee(empNo, lastName, firstName, birthday, Double.parseDouble(hourlyRate));

            if (employeeController.createEmployee(emp)) {
                setPayrollStatus("Created employee " + empNo + ".");
                updatePayrollDetailFields(emp);
                setSinglePayrollOutput(buildEmployeeDetails(emp));
                return;
            }

            DialogUtils.showError(this,
                    "Unable to create employee record.",
                    "Create Failed");
            return;
        }
    }

    private void displayUpdateEmployeeDialog() {
        String empNo = ValidationUtils.normalizeText(empNoFieldPayroll.getText());
        if (!validatePayrollEmployeeNumberInput(empNo)) {
            return;
        }

        Employee existing = employeeController.findByEmpNo(empNo);
        if (existing == null) {
            DialogUtils.showError(this,
                    "Employee number not found.",
                    "Lookup Failed");
            return;
        }

        JTextField firstNameField = new JTextField(existing.getFirstName(), 12);
        JTextField lastNameField = new JTextField(existing.getLastName(), 12);
        JTextField birthdayField = new JTextField(existing.getBirthday(), 12);
        JTextField hourlyRateField = new JTextField(String.valueOf(existing.getHourlyRate()), 12);

        while (true) {
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 6, 6, 6);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(new JLabel("Employee Number:"), gbc);
            gbc.gridx = 1;
            panel.add(new JLabel(existing.getEmpNo()), gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(new JLabel("First Name:"), gbc);
            gbc.gridx = 1;
            panel.add(firstNameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(new JLabel("Last Name:"), gbc);
            gbc.gridx = 1;
            panel.add(lastNameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            panel.add(new JLabel("Birthday (MM/DD/YYYY):"), gbc);
            gbc.gridx = 1;
            panel.add(birthdayField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            panel.add(new JLabel("Hourly Rate:"), gbc);
            gbc.gridx = 1;
            panel.add(hourlyRateField, gbc);

            int option = JOptionPane.showConfirmDialog(this, panel,
                    "Update Employee", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String firstName = ValidationUtils.normalizeText(firstNameField.getText());
            String lastName = ValidationUtils.normalizeText(lastNameField.getText());
            String birthday = ValidationUtils.normalizeText(birthdayField.getText());
            String hourlyRate = ValidationUtils.normalizeText(hourlyRateField.getText());

            if (!validateEmployeeRecordFields(empNo, firstName, lastName, birthday, hourlyRate)) {
                continue;
            }

            Employee updated = new Employee(empNo, lastName, firstName, birthday,
                    existing.getAddress(), existing.getPhoneNumber(), existing.getSssNo(), existing.getPhilhealthNo(), existing.getTinNo(), existing.getPagibigNo(),
                    existing.getStatus(), existing.getPosition(), existing.getImmediateSupervisor(), existing.getBasicSalary(), existing.getRiceSubsidy(), existing.getPhoneAllowance(), existing.getClothingAllowance(),
                    existing.getGrossSemiMonthlyRate(), Double.parseDouble(hourlyRate), existing.getComputedGross(), existing.getComputedDeductions(), existing.getComputedNet());

            if (employeeController.updateEmployee(updated)) {
                setPayrollStatus("Updated employee " + empNo + ".");
                updatePayrollDetailFields(updated);
                setSinglePayrollOutput(buildEmployeeDetails(updated));
                return;
            }

            DialogUtils.showError(this,
                    "Unable to update employee record.",
                    "Update Failed");
            return;
        }
    }

    private void displayDeleteEmployeeDialog() {
        String empNo = ValidationUtils.normalizeText(empNoFieldPayroll.getText());
        if (!validatePayrollEmployeeNumberInput(empNo)) {
            return;
        }

        Employee existing = employeeController.findByEmpNo(empNo);
        if (existing == null) {
            DialogUtils.showError(this,
                    "Employee number not found.",
                    "Lookup Failed");
            return;
        }

        if (!DialogUtils.confirmYesNo(this,
                "Delete employee " + empNo + "? This cannot be undone.",
                "Confirm Delete")) {
            return;
        }
        
        if (employeeController.deleteEmployee(empNo)) {
            setPayrollStatus("Deleted employee " + empNo + ".");
            empNameFieldPayroll.setText("");
            payCoverageFieldPayroll.setText("June - December 2024");
            setSinglePayrollOutput("Employee " + empNo + " has been deleted.");
        } else{
            DialogUtils.showError(this,
                "Unable to delete employee record.",
                "Delete Failed");
        }
    }

    private boolean validateEmployeeRecordFields(String empNo,
                                                 String firstName,
                                                 String lastName,
                                                 String birthday,
                                                 String hourlyRate) {
        if (ValidationUtils.isBlank(empNo)) {
            DialogUtils.showError(this,
                    "Employee Number is required.",
                    "Input Required");
            return false;
        }
        if (!ValidationUtils.isValidEmployeeId(empNo)) {
            DialogUtils.showError(this,
                    "Employee Number must contain only digits.",
                    "Invalid Input");
            return false;
        }
        if (ValidationUtils.isBlank(firstName)) {
            DialogUtils.showError(this,
                    "First Name is required.",
                    "Invalid Input");
            return false;
        }
        if (!ValidationUtils.isValidName(firstName)) {
            DialogUtils.showError(this,
                    "First Name may contain only letters, spaces, or hyphens.",
                    "Invalid Input");
            return false;
        }
        if (ValidationUtils.isBlank(lastName)) {
            DialogUtils.showError(this,
                    "Last Name is required.",
                    "Invalid Input");
            return false;
        }
        if (!ValidationUtils.isValidName(lastName)) {
            DialogUtils.showError(this,
                    "Last Name may contain only letters, spaces, or hyphens.",
                    "Invalid Input");
            return false;
        }
        if (ValidationUtils.isBlank(birthday)) {
            DialogUtils.showError(this,
                    "Birthday is required.",
                    "Invalid Input");
            return false;
        }
        if (!birthday.matches("^(0[1-9]|1[0-2])/(0[1-9]|[12][0-9]|3[01])/(\\d{4})$")) {
            DialogUtils.showError(this,
                    "Birthday must use MM/DD/YYYY format.",
                    "Invalid Input");
            return false;
        }
        if (ValidationUtils.isBlank(hourlyRate)) {
            DialogUtils.showError(this,
                    "Hourly Rate is required.",
                    "Invalid Input");
            return false;
        }
        if (!ValidationUtils.isValidPositiveAmount(hourlyRate)) {
            DialogUtils.showError(this,
                    "Hourly Rate must be a positive number.",
                    "Invalid Input");
            return false;
        }
        return true;
    }

    /**
     * Clears the employee profile fields and resets the employee action button state.
     */
    private boolean validatePayrollEmployeeNumberInput(String empNo) {
        if (ValidationUtils.isBlank(empNo)) {
            DialogUtils.showError(this,
                    "Employee Number is required. Enter the employee number and try again.",
                    "Input Required");
            if (empNoFieldPayroll != null) {
                empNoFieldPayroll.requestFocusInWindow();
            }
            return false;
        }
        if (!ValidationUtils.isDigitsOnly(empNo)) {
            DialogUtils.showError(this,
                    "Employee Number must contain only digits.",
                    "Invalid Input");
            if (empNoFieldPayroll != null) {
                empNoFieldPayroll.requestFocusInWindow();
            }
            return false;
        }
        return true;
    }

    private void updatePayrollDetailFields(Employee emp) {
        if (empNameFieldPayroll != null) {
            empNameFieldPayroll.setText(emp.getLastName() + ", " + emp.getFirstName());
        }
        if (empNoFieldPayroll != null) {
            empNoFieldPayroll.setText(emp.getEmpNo());
        }
        if (payCoverageFieldPayroll != null) {
            payCoverageFieldPayroll.setText("June - December 2024");
        }
    }

    private void setPayrollStatus(String message) {
        if (payrollStatusLabel != null) {
            payrollStatusLabel.setText(message);
        }
    }

    private void setSinglePayrollOutput(String text) {
        if (outputAreaPayroll != null) {
            outputAreaPayroll.setText(text);
            outputAreaPayroll.setCaretPosition(0);
        }
    }

    private void setAllPayrollOutput(String text) {
        if (allOutputAreaPayroll != null) {
            allOutputAreaPayroll.setText(text);
            allOutputAreaPayroll.setCaretPosition(0);
        }
    }

    /**
     * Opens the payroll summary from the all-employees view.
     */
    private void handlePrintPayroll() {
        if (employees == null || employees.isEmpty()) {
            DialogUtils.showError(this,
                    "No employee records found.",
                    "Payroll Summary");
            return;
        }

        handlePayrollSummary();
    }

    /**
     * Displays a summary of all employee records in the output area.
     */
    private void displayAllEmployeeDetails() {
        if (employees == null || employees.isEmpty()) {
            DialogUtils.showError(this,
                    "No employee records found.",
                    "Employee Details");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("All Employees Summary\n");
        sb.append(String.format("Pay Coverage: June - December %d\n\n", YEAR));

        for (Employee emp : employees) {
            sb.append(String.format("Employee No.: %s\n", emp.getEmpNo()));
            sb.append(String.format("Name: %s, %s\n", emp.getLastName(), emp.getFirstName()));
            sb.append(String.format("Birthday: %s\n", emp.getBirthday()));
            sb.append(String.format("Hourly Rate: %.2f\n", emp.getHourlyRate()));
            sb.append(String.format("Computed Gross: %.2f\n", emp.getComputedGross()));
            sb.append(String.format("Computed Deductions: %.2f\n", emp.getComputedDeductions()));
            sb.append(String.format("Computed Net: %.2f\n", emp.getComputedNet()));
            sb.append("\n");
        }

        empNameFieldPayroll.setText("All Employees");
        payCoverageFieldPayroll.setText("June - December 2024");
        setAllPayrollOutput(sb.toString());
        setPayrollStatus("Showing all employee details.");
    }

    /**
     * Feature 5: Generates and displays a company wide payroll summary dialog
     * Reuses PayrollSummaryController (reuses SalaryComputationModule from Feature 3)
     */
    private void handlePayrollSummary() {
        if (employees == null || employees.isEmpty()) {
            DialogUtils.showError(this,
                    "No employee records found.",
                    "Payroll Summary");
            return;
        }

        PayrollSummaryController.PayrollSummary summary =
                PayrollSummaryController.generatePayrollSummary(employees, attendanceRecords);

        if (summary == null) {
            DialogUtils.showError(this,
                    "Unable to generate summary. No records to process.",
                    "Payroll Summary");
            return;
        }

        String message = PayrollSummaryController.formatSummaryMessage(summary);
        DialogUtils.showInfo(this, message, "Payroll Summary");

        // Optional part:  Ask to export
        boolean export = DialogUtils.confirmYesNo(this,
                "Export payroll summary to PayrollSummary.csv?",
                "Export Summary");

        if (export) {
            boolean success = PayrollSummaryController.exportSummaryToCSV(
                    summary, "PayrollSummary.csv");
            if (success) {
                DialogUtils.showInfo(this,
                        "Payroll summary exported successfully.\nSaved as: PayrollSummary.csv",
                        "Export Successful");
            } else {
                DialogUtils.showError(this,
                        "Failed to export payroll summary.",
                        "Export Error");
            }
        }
    }
    
    /**
     * Builds a company-wide payroll report grouped by cutoff period across all employees.
     *
     * @return the complete formatted payroll report text
     */
    private String buildCombinedPayrollReportForAllEmployees() {
        StringBuilder sb = new StringBuilder();
        sb.append("Combined Payroll Report for All Employees\n");
        sb.append(String.format("Pay Coverage: June - December %d\n\n", YEAR));

        double grandTotalGross = 0.0;
        double grandTotalDeductions = 0.0;
        double grandTotalNet = 0.0;

        for (int month = 6; month <= 12; month++) {
            String monthName = MONTH_NAMES[month];
            double totalHoursFirst = 0.0;
            double totalHoursSecond = 0.0;
            double totalGrossFirst = 0.0;
            double totalGrossSecond = 0.0;
            double totalSssSecond = 0.0;
            double totalPhilHealthSecond = 0.0;
            double totalPagIbigSecond = 0.0;
            double totalTaxSecond = 0.0;
            double totalDeductionsSecond = 0.0;
            double totalNetFirst = 0.0;
            double totalNetSecond = 0.0;
            int employeeCount = 0;

            for (Employee emp : employees) {
                SalaryComputationModule.SalaryComputationResult result =
                        SalaryComputationModule.computeSalary(emp, attendanceRecords);
                double[] monthlyDeductions = result.getMonthlyDeductions();
                double[] hours = PayrollController.getAttendance(emp.getEmpNo(), attendanceRecords, month);
                double firstHalf = hours[0];
                double secondHalf = hours[1];

                double gross1 = firstHalf * emp.getHourlyRate();
                double gross2 = secondHalf * emp.getHourlyRate();
                double totalDed = monthlyDeductions[month - 6];

                double net1 = gross1;
                double net2 = Math.max(0, gross2 - totalDed);

                totalHoursFirst += firstHalf;
                totalHoursSecond += secondHalf;
                totalGrossFirst += gross1;
                totalGrossSecond += gross2;
                totalDeductionsSecond += totalDed;
                totalNetFirst += net1;
                totalNetSecond += net2;
                employeeCount++;
            }

            grandTotalGross += totalGrossFirst + totalGrossSecond;
            grandTotalDeductions += totalDeductionsSecond;
            grandTotalNet += totalNetFirst + totalNetSecond;

            sb.append(String.format("================ %s ================\n", monthName));
            sb.append(String.format("Employees Processed: %d\n", employeeCount));
            sb.append("\n");
            sb.append(String.format("===== Cutoff Date: %s 1 to 15 =====\n", monthName));
            sb.append(String.format("Total Hours Worked: %.2f\n", totalHoursFirst));
            sb.append(String.format("Total Gross Salary: %.2f\n", totalGrossFirst));
            sb.append(String.format("Total Net Salary: %.2f\n", totalNetFirst));
            sb.append("\n");
            sb.append(String.format("==== Cutoff Date: %s 16 to %d ====\n", monthName, java.time.YearMonth.of(YEAR, month).lengthOfMonth()));
            sb.append(String.format("Total Hours Worked: %.2f\n", totalHoursSecond));
            sb.append(String.format("Total Gross Salary: %.2f\n", totalGrossSecond));
            sb.append("Deductions\n");
            sb.append(String.format("    SSS: %.2f\n", totalSssSecond));
            sb.append(String.format("    PhilHealth: %.2f\n", totalPhilHealthSecond));
            sb.append(String.format("    Pag-IBIG: %.2f\n", totalPagIbigSecond));
            sb.append(String.format("    Tax: %.2f\n", totalTaxSecond));
            sb.append(String.format("    Total Deductions: %.2f\n", totalDeductionsSecond));
            sb.append(String.format("Net Salary: %.2f\n", totalNetSecond));
            sb.append("\n");
        }

        sb.append(String.format("Total Gross: %.2f%n", grandTotalGross));
        sb.append(String.format("Total Deductions: %.2f%n", grandTotalDeductions));
        sb.append(String.format("Total Net Pay: %.2f%n", grandTotalNet));

        return sb.toString();
    }

    /**
     * Constructs the full payroll report for a single employee from June through December.
     *
     * @param emp the employee whose payroll report is being built
     * @return the complete formatted payroll report text
     */
    private String buildPayrollReport(Employee emp) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Employee Number: %s\n", emp.getEmpNo()));
        sb.append(String.format("Name: %s, %s\n", emp.getLastName(), emp.getFirstName()));
        sb.append(String.format("Birthday: %s\n", emp.getBirthday()));
        sb.append(String.format("Hourly Rate: %.2f\n", emp.getHourlyRate()));
        sb.append(String.format("Pay Coverage: June - December %d\n\n", YEAR));

        double totalGross = 0.0;
        double totalDeductions = 0.0;
        double totalNet = 0.0;

        for (int month = 6; month <= 12; month++) {
            String monthName = MONTH_NAMES[month];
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
            double totalDed = sss + philhealth + pagibig + tax;

            double net1 = gross1; // first cutoff has no deductions in existing logic
            double net2 = Math.max(0, gross2 - totalDed);

            totalGross += monthlyGross;
            totalDeductions += totalDed;
            totalNet += net1 + net2;

            sb.append(String.format("================ %s ================\n", monthName));
            sb.append(String.format("Employee No.: %s\n", emp.getEmpNo()));
            sb.append(String.format("Employee: %s, %s\n", emp.getLastName(), emp.getFirstName()));
            sb.append(String.format("Birthday: %s\n", emp.getBirthday()));
            sb.append("\n");
            sb.append(String.format("===== Cutoff Date: %s 1 to 15 =====\n", monthName));
            sb.append(String.format("Total Hours Worked: %.2f\n", firstHalf));
            sb.append(String.format("Gross Salary: %.2f\n", gross1));
            sb.append(String.format("Net Salary: %.2f\n", net1));
            sb.append("\n");
            sb.append(String.format("==== Cutoff Date: %s 16 to %d ====\n", monthName, java.time.YearMonth.of(YEAR, month).lengthOfMonth()));
            sb.append(String.format("Total Hours Worked: %.2f\n", secondHalf));
            sb.append(String.format("Gross Salary: %.2f\n", gross2));
            sb.append("Deductions\n");
            sb.append(String.format("    SSS: %.2f\n", sss));
            sb.append(String.format("    PhilHealth: %.2f\n", philhealth));
            sb.append(String.format("    Pag-IBIG: %.2f\n", pagibig));
            sb.append(String.format("    Tax: %.2f\n", tax));
            sb.append(String.format("    Total Deductions: %.2f\n", totalDed));
            sb.append(String.format("Net Salary: %.2f\n", net2));
            sb.append("\n");
        }

        emp.setComputedGross(totalGross);
        emp.setComputedDeductions(totalDeductions);
        emp.setComputedNet(totalNet);

        sb.append(String.format("Total Gross: %.2f%n", totalGross));
        sb.append(String.format("Total Deductions: %.2f%n", totalDeductions));
        sb.append(String.format("Total Net Pay: %.2f%n", totalNet));

        return sb.toString();
    }

    /**
     * Builds a short, human-readable employee detail block for display.
     *
     * @param emp the employee whose details are being displayed
     * @return formatted employee detail text
     */
    private String buildEmployeeDetails(Employee emp) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Employee Number: %s\n", emp.getEmpNo()));
        sb.append(String.format("Name: %s, %s\n", emp.getLastName(), emp.getFirstName()));
        sb.append(String.format("Birthday: %s\n", emp.getBirthday()));
        sb.append(String.format("Hourly Rate: %s\n", emp.getHourlyRate()));
        sb.append(String.format("Computed Gross: %s\n", emp.getComputedGross()));
        sb.append(String.format("Computed Deductions: %s\n", emp.getComputedDeductions()));
        sb.append(String.format("Computed Net: %s\n", emp.getComputedNet()));
        return sb.toString();
    }

    private void styleActionButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(new Color(48, 67, 93));
        button.setBackground(new Color(245, 248, 252));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(new RoundedShadowBorder(14, new Color(214, 221, 230), new Color(168, 182, 198)));
        button.setPreferredSize(new Dimension(220, 38));
        button.setMaximumSize(new Dimension(220, 38));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
    }

    private static class RoundedShadowBorder extends AbstractBorder {
        private final int radius;
        private final Color shadowColor;
        private final Color borderColor;

        RoundedShadowBorder(int radius, Color shadowColor, Color borderColor) {
            this.radius = radius;
            this.shadowColor = shadowColor;
            this.borderColor = borderColor;
        }

        @Override
        public void paintBorder(java.awt.Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(shadowColor);
            g2.drawRoundRect(x + 2, y + 3, width - 5, height - 6, radius, radius);
            g2.setColor(borderColor);
            g2.drawRoundRect(x + 1, y + 1, width - 5, height - 6, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(java.awt.Component c) {
            return new Insets(4, 8, 6, 8);
        }
    }

    public void resetScreen() {
        if (empNoFieldPayroll != null) empNoFieldPayroll.setText("");
        if (empNameFieldPayroll != null) empNameFieldPayroll.setText("");
        if (payCoverageFieldPayroll != null) payCoverageFieldPayroll.setText("June - December 2024");
        if (outputAreaPayroll != null) outputAreaPayroll.setText("");
        if (allOutputAreaPayroll != null) allOutputAreaPayroll.setText("");
        if (payrollStatusLabel != null) payrollStatusLabel.setText("Choose a payroll mode to begin.");
        if (payrollModeLayout != null && payrollModeContent != null) {
            payrollModeLayout.show(payrollModeContent, "single");
        }
    }

}