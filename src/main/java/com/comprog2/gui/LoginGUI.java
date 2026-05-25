package com.comprog2.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.YearMonth;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

import com.comprog2.controller.PayrollController;
import com.comprog2.filehandler.CSVHandler;
import static com.comprog2.main.MotorphPayrollSystem.ATT_FILE;
import static com.comprog2.main.MotorphPayrollSystem.EMP_FILE;
import static com.comprog2.main.MotorphPayrollSystem.YEAR;
import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

/**
 * GUI layer for login, employee profile viewing, and payroll dashboard actions.
 */
public class LoginGUI extends JFrame {

    private enum UserRole {
        EMPLOYEE,
        PAYROLL_STAFF
    }

    // Fixed login values based on current requirement.
    private static final String EMPLOYEE_USERNAME = "employee";
    private static final String PAYROLL_STAFF_USERNAME = "payroll_staff";
    private static final String DEFAULT_PASSWORD = "12345";

    // Current account-to-employee mapping for employee login.
    private static final String DEFAULT_EMPLOYEE_ACCOUNT_EMP_NO = "10001";

    private static final String[] MONTH_NAMES = {
            "", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    // Data used by the GUI.
    private final List<Employee> employees;
    private final List<Attendance> attendanceRecords;

    // Shared navigation components.
    private CardLayout cards;
    private JPanel cardPanel;

    // Login components.
    private JTextField usernameField;
    private JPasswordField passwordField;

    // Employee UI components.
    private JTextField empNoFieldEmployee;
    private JTextField nameFieldEmployee;
    private JTextField birthdayFieldEmployee;
    private JTextField hourlyRateFieldEmployee;
    private JButton showComputationButton;
    private JLabel loggedInAsLabel;
    private Employee selectedEmployeeProfile;

    // Payroll dashboard components.
    private JTextField empNoFieldPayroll;
    private JTextArea outputAreaPayroll;
    private UserRole currentRole;
    private String loggedInEmployeeNo;

    // Builds the main window and loads data from CSV files.
    public LoginGUI() {
        setTitle("MotorPH Payroll System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setResizable(false);

        employees = CSVHandler.loadEmployees(EMP_FILE);
        attendanceRecords = CSVHandler.loadAttendance(ATT_FILE);

        initComponents();
    }

    // Creates the card layout and registers all screens.
    private void initComponents() {
        // CardLayout lets us switch screens in one window.
        cards = new CardLayout();
        cardPanel = new JPanel(cards);

        // Register each screen with a key name.
        cardPanel.add(createLoginPanel(), "login");
        cardPanel.add(createEmployeePanel(), "employee");
        cardPanel.add(createPayrollPanel(), "payroll");

        add(cardPanel);
        cards.show(cardPanel, "login");
    }

    // Creates the login screen.
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 24));
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("MOTOR PH PAYROLL", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        panel.add(title, BorderLayout.NORTH);

        // Center form area for username and password.
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        form.add(passwordField, gbc);

        panel.add(form, BorderLayout.CENTER);

        // Login button triggers credential checking.
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> onLogin());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Creates the Employee UI based on the architecture flow.
    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        loggedInAsLabel = new JLabel("", SwingConstants.LEFT);
        loggedInAsLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panel.add(loggedInAsLabel, BorderLayout.NORTH);

        JPanel profileBox = new JPanel(new GridBagLayout());
        profileBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(Color.GRAY),
                        "EMPLOYEE DETAILS",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14)
                ),
                new EmptyBorder(12, 12, 12, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        profileBox.add(new JLabel("Employee Number:"), gbc);

        gbc.gridx = 1;
        empNoFieldEmployee = new JTextField(16);
        // Employee cannot edit this to prevent viewing other employee records.
        empNoFieldEmployee.setEditable(false);
        profileBox.add(empNoFieldEmployee, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        profileBox.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        nameFieldEmployee = new JTextField(22);
        nameFieldEmployee.setEditable(false);
        profileBox.add(nameFieldEmployee, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        profileBox.add(new JLabel("Birthday:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        birthdayFieldEmployee = new JTextField(22);
        birthdayFieldEmployee.setEditable(false);
        profileBox.add(birthdayFieldEmployee, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        profileBox.add(new JLabel("Hourly Rate:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        hourlyRateFieldEmployee = new JTextField(22);
        hourlyRateFieldEmployee.setEditable(false);
        profileBox.add(hourlyRateFieldEmployee, gbc);

        panel.add(profileBox, BorderLayout.CENTER);

        // Enabled only after valid employee details are loaded.
        showComputationButton = new JButton("Show computation");
        showComputationButton.setEnabled(false);
        showComputationButton.addActionListener(e -> showEmployeeComputation());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.add(showComputationButton);
        footer.add(logoutButton);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // Creates the Payroll Dashboard UI based on the architecture flow.
    private JPanel createPayrollPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Payroll Dashboard", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panel.add(title, BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(12, 0));

        JPanel menuPanel = new JPanel(new BorderLayout(0, 10));
        menuPanel.setBorder(BorderFactory.createTitledBorder("MENU"));

        JPanel menuButtons = new JPanel(new GridLayout(0, 1, 0, 8));

        // Payroll staff action buttons.
        JButton oneEmpButton = new JButton("Process Payroll (Single Employee)");
        oneEmpButton.addActionListener(e -> displayPayrollForOne());
        menuButtons.add(oneEmpButton);

        JButton allEmpButton = new JButton("Process Payroll (All Employees)");
        allEmpButton.addActionListener(e -> displayPayrollForAll());
        menuButtons.add(allEmpButton);

        JButton summaryButton = new JButton("View Payroll Summary");
        summaryButton.addActionListener(e -> displayPayrollSummary());
        menuButtons.add(summaryButton);

        JButton employeeDetailsButton = new JButton("View Employee Details");
        employeeDetailsButton.addActionListener(e -> displayPayrollEmployeeDetails());
        menuButtons.add(employeeDetailsButton);

        menuPanel.add(menuButtons, BorderLayout.NORTH);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        JPanel logoutHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logoutHolder.add(logoutButton);
        menuPanel.add(logoutHolder, BorderLayout.SOUTH);

        JPanel outputPanel = new JPanel(new BorderLayout(0, 10));
        outputPanel.setBorder(BorderFactory.createTitledBorder("EMPLOYEE DETAILS / PAYROLL OUTPUT"));

        // Shared input field used by payroll dashboard actions.
        JPanel employeeInputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        employeeInputRow.add(new JLabel("Enter Employee Number:"));
        empNoFieldPayroll = new JTextField(20);
        employeeInputRow.add(empNoFieldPayroll);
        outputPanel.add(employeeInputRow, BorderLayout.NORTH);

        outputAreaPayroll = new JTextArea();
        outputAreaPayroll.setEditable(false);
        outputAreaPayroll.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(outputAreaPayroll);
        outputPanel.add(scroll, BorderLayout.CENTER);

        main.add(menuPanel, BorderLayout.WEST);
        main.add(outputPanel, BorderLayout.CENTER);

        panel.add(main, BorderLayout.CENTER);
        return panel;
    }

    // Handles login button action and routes user to the correct dashboard.
    private void onLogin() {
        // Step 1: Read values from login form.
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Step 2: Validate credentials.
        UserRole role = authenticate(username, password);
        if (role == null) {
            JOptionPane.showMessageDialog(this,
                    "Incorrect username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (role == UserRole.EMPLOYEE) {
            // Step 3A: Resolve which employee number is tied to this account.
            String accountEmpNo = resolveEmployeeAccountEmpNo(username);
            if (accountEmpNo == null) {
                JOptionPane.showMessageDialog(this,
                        "Employee account is not mapped to an employee number.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Step 4A: Ask employee to confirm employee number before access.
            if (!promptEmployeeNumberVerification(accountEmpNo)) {
                usernameField.setText("");
                passwordField.setText("");
                cards.show(cardPanel, "login");
                return;
            }

            // Step 5A: Save employee session and open employee screen.
            currentRole = UserRole.EMPLOYEE;
            loggedInEmployeeNo = accountEmpNo;
            loggedInAsLabel.setText("Logged in as Employee");
            clearEmployeeProfile();
            loadEmployeeProfile();
            cards.show(cardPanel, "employee");
        } else {
            // Step 3B: Payroll staff goes directly to payroll dashboard.
            currentRole = UserRole.PAYROLL_STAFF;
            loggedInEmployeeNo = null;
            empNoFieldPayroll.setText("");
            outputAreaPayroll.setText("");
            cards.show(cardPanel, "payroll");
        }

        // Clear login input for safety and cleaner next login.
        usernameField.setText("");
        passwordField.setText("");
    }

    // Returns to login screen and clears role-specific temporary state.
    private void logout() {
        // End current session values.
        currentRole = null;
        loggedInEmployeeNo = null;
        usernameField.setText("");
        passwordField.setText("");
        clearEmployeeProfile();
        cards.show(cardPanel, "login");
    }

    // Loads and displays employee profile details in the Employee UI.
    private void loadEmployeeProfile() {
        String empNo;
        if (currentRole == UserRole.EMPLOYEE) {
            // Employee role is locked to only one employee number.
            if (loggedInEmployeeNo == null || loggedInEmployeeNo.isBlank()) {
                JOptionPane.showMessageDialog(this,
                        "No employee is linked to this session.",
                        "Access Denied",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            empNo = loggedInEmployeeNo;
            empNoFieldEmployee.setText(empNo);
        } else {
            empNo = empNoFieldEmployee.getText().trim();
            if (empNo.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter an employee number.",
                        "Input Required",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Employee emp = findByEmpNo(empNo);
        if (emp == null) {
            JOptionPane.showMessageDialog(this,
                    "Employee number not found.",
                    "Lookup Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Extra access check before showing profile data.
        if (currentRole == UserRole.EMPLOYEE && !emp.getEmpNo().equals(loggedInEmployeeNo)) {
            JOptionPane.showMessageDialog(this,
                    "Unauthorized access. Employee number does not match logged-in account.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE);
            showComputationButton.setEnabled(false);
            return;
        }

        selectedEmployeeProfile = emp;
        // Fill profile fields in read-only text boxes.
        nameFieldEmployee.setText(emp.getLastName() + ", " + emp.getFirstName());
        birthdayFieldEmployee.setText(emp.getBirthday());
        hourlyRateFieldEmployee.setText(String.format("%.2f", emp.getHourlyRate()));
        showComputationButton.setEnabled(true);
    }

    // Shows payroll computation in a separate dialog page for the selected employee.
    private void showEmployeeComputation() {
        if (selectedEmployeeProfile == null) {
            JOptionPane.showMessageDialog(this,
                    "Load employee details first.",
                    "No Employee Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Open payroll details in a modal dialog (must close before returning).
        JDialog dialog = new JDialog(this, "Payroll Computation", true);
        dialog.setLayout(new BorderLayout(0, 8));
        dialog.setSize(760, 560);
        dialog.setLocationRelativeTo(this);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setText(buildPayrollReport(selectedEmployeeProfile));

        dialog.add(new JScrollPane(area), BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(closeButton);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // Processes payroll report for one employee number.
    private void displayPayrollForOne() {
        // Payroll dashboard: generate report for one entered employee number.
        String empNo = empNoFieldPayroll.getText().trim();
        if (empNo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter an employee number.",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = findByEmpNo(empNo);
        if (emp == null) {
            JOptionPane.showMessageDialog(this,
                    "Employee number not found.",
                    "Lookup Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        outputAreaPayroll.setText(buildPayrollReport(emp));
    }

    // Processes payroll reports for all employees.
    private void displayPayrollForAll() {
        // Only payroll_staff can process all employees.
        if (!requirePayrollStaffAccess("Process Payroll (All Employees)")) {
            return;
        }

        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No employee data is available.",
                    "Data Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Employee emp : employees) {
            sb.append(buildPayrollReport(emp));
            sb.append("\n=======================================================\n\n");
        }

        outputAreaPayroll.setText(sb.toString());
    }

    // Shows consolidated monthly payroll summary for all employees.
    private void displayPayrollSummary() {
        // Only payroll_staff can view summary totals.
        if (!requirePayrollStaffAccess("View Payroll Summary")) {
            return;
        }

        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No employee data is available.",
                    "Data Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        outputAreaPayroll.setText(buildPayrollSummary(employees));
    }

    // Searches and shows basic employee details in the payroll dashboard output area.
    private void displayPayrollEmployeeDetails() {
        // Payroll dashboard: show basic details of one employee number.
        String empNo = empNoFieldPayroll.getText().trim();
        if (empNo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter an employee number.",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = findByEmpNo(empNo);
        if (emp == null) {
            JOptionPane.showMessageDialog(this,
                    "Employee number not found.",
                    "Lookup Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        outputAreaPayroll.setText(buildEmployeeDetails(emp));
    }

    // Clears employee profile fields and resets button state.
    private void clearEmployeeProfile() {
        // Reset all employee-view state when logging out or switching sessions.
        selectedEmployeeProfile = null;
        if (empNoFieldEmployee != null) {
            empNoFieldEmployee.setText("");
        }
        if (nameFieldEmployee != null) {
            nameFieldEmployee.setText("");
        }
        if (birthdayFieldEmployee != null) {
            birthdayFieldEmployee.setText("");
        }
        if (hourlyRateFieldEmployee != null) {
            hourlyRateFieldEmployee.setText("");
        }
        if (showComputationButton != null) {
            showComputationButton.setEnabled(false);
        }
    }

    // Restricts sensitive payroll actions to payroll_staff role only.
    private boolean requirePayrollStaffAccess(String actionName) {
        // Guard clause for staff-only dashboard actions.
        if (currentRole == UserRole.PAYROLL_STAFF) {
            return true;
        }

        JOptionPane.showMessageDialog(this,
                actionName + " is only accessible to payroll_staff.",
                "Access Denied",
                JOptionPane.WARNING_MESSAGE);
        return false;
    }

    // Checks credentials and returns matching role.
    private UserRole authenticate(String username, String password) {
        // Valid account #1: regular employee account.
        if (EMPLOYEE_USERNAME.equals(username) && DEFAULT_PASSWORD.equals(password)) {
            return UserRole.EMPLOYEE;
        }
        // Valid account #2: payroll staff account.
        if (PAYROLL_STAFF_USERNAME.equals(username) && DEFAULT_PASSWORD.equals(password)) {
            return UserRole.PAYROLL_STAFF;
        }
        return null;
    }

    // Resolves which employee number is tied to a specific employee account.
    private String resolveEmployeeAccountEmpNo(String username) {
        // Current mapping uses one fixed employee account.
        if (EMPLOYEE_USERNAME.equals(username)) {
            return DEFAULT_EMPLOYEE_ACCOUNT_EMP_NO;
        }
        return null;
    }

    // Prompts employee to enter the linked employee number before showing employee data.
    private boolean promptEmployeeNumberVerification(String expectedEmpNo) {
        // Prevent login to an unmapped/nonexistent employee record.
        if (findByEmpNo(expectedEmpNo) == null) {
            JOptionPane.showMessageDialog(this,
                    "Mapped employee number does not exist in employee records.",
                    "Data Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        while (true) {
            // Ask for employee number after successful username/password check.
            String enteredEmpNo = JOptionPane.showInputDialog(
                    this,
                    "Enter Employee Number",
                    "Employee Verification",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (enteredEmpNo == null) {
                // User clicked Cancel: allow return to login page.
                int cancelChoice = JOptionPane.showConfirmDialog(
                        this,
                        "Return to login page?",
                        "Verification Cancelled",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (cancelChoice == JOptionPane.YES_OPTION) {
                    return false;
                }
                continue;
            }

            enteredEmpNo = enteredEmpNo.trim();
            if (enteredEmpNo.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter an employee number.",
                        "Input Required",
                        JOptionPane.WARNING_MESSAGE);
                continue;
            }

            if (expectedEmpNo.equals(enteredEmpNo)) {
                // Verified: entered value matches logged-in account mapping.
                return true;
            }

            // Mismatch: show required security message and let user choose next step.
            int option = JOptionPane.showOptionDialog(
                    this,
                    "Unauthorized access. Employee number does not match logged-in account.",
                    "Access Denied",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.ERROR_MESSAGE,
                    null,
                    new String[]{"Retry", "Return to Login"},
                    "Retry"
            );

            if (option != 0) {
                return false;
            }
        }
    }

    // Finds one employee by employee number.
    private Employee findByEmpNo(String empNo) {
        for (Employee employee : employees) {
            if (employee.getEmpNo().equals(empNo)) {
                return employee;
            }
        }
        return null;
    }

    // Builds one employee payroll report from June to December.
    private String buildPayrollReport(Employee emp) {
        StringBuilder sb = new StringBuilder();

        // Build cutoff reports from June to December.
        for (int month = 6; month <= 12; month++) {
            appendMonthlySection(sb, emp, month);
        }

        return sb.toString();
    }

    // Builds a short details block for one employee.
    private String buildEmployeeDetails(Employee emp) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Employee Number: %s\n", emp.getEmpNo()));
        sb.append(String.format("Name: %s, %s\n", emp.getLastName(), emp.getFirstName()));
        sb.append(String.format("Birthday: %s\n", emp.getBirthday()));
        sb.append(String.format("Hourly Rate: %.2f\n", emp.getHourlyRate()));
        return sb.toString();
    }

    // Builds a payroll summary for all employees (June to December).
    private String buildPayrollSummary(List<Employee> allEmployees) {
        StringBuilder sb = new StringBuilder();
        sb.append("Payroll Summary (All Employees)\n");
        sb.append(String.format("Employee Count: %d\n\n", allEmployees.size()));

        double overallGross = 0;
        double overallDeductions = 0;
        double overallNet = 0;

        for (int month = 6; month <= 12; month++) {
            String monthName = MONTH_NAMES[month];
            double monthHours = 0;
            double monthGross = 0;
            double monthDeductions = 0;
            double monthNet = 0;

            for (Employee emp : allEmployees) {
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

                monthHours += firstHalf + secondHalf;
                monthGross += monthlyGross;
                monthDeductions += totalDeductions;
                monthNet += Math.max(0, monthlyGross - totalDeductions);
            }

            overallGross += monthGross;
            overallDeductions += monthDeductions;
            overallNet += monthNet;

            sb.append(String.format("============== %s ==============\n", monthName));
            sb.append(String.format("Total Hours Worked: %.2f\n", monthHours));
            sb.append(String.format("Total Gross Pay: %.2f\n", monthGross));
            sb.append(String.format("Total Deductions: %.2f\n", monthDeductions));
            sb.append(String.format("Total Net Pay: %.2f\n\n", monthNet));
        }

        sb.append("=========== OVERALL TOTALS ===========\n");
        sb.append(String.format("Overall Gross Pay: %.2f\n", overallGross));
        sb.append(String.format("Overall Deductions: %.2f\n", overallDeductions));
        sb.append(String.format("Overall Net Pay: %.2f\n", overallNet));

        return sb.toString();
    }

    // Appends one month payroll breakdown to the current report output.
    private void appendMonthlySection(StringBuilder sb, Employee emp, int month) {
        String monthName = MONTH_NAMES[month];
        int monthDays = YearMonth.of(YEAR, month).lengthOfMonth();
        double[] hours = PayrollController.getAttendance(emp.getEmpNo(), attendanceRecords, month);

        // Split hours by cutoff period: 1-15 and 16-end of month.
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
        sb.append(String.format("Employee No.: %s\n", emp.getEmpNo()));
        sb.append(String.format("Employee: %s, %s\n", emp.getLastName(), emp.getFirstName()));
        sb.append(String.format("Birthday: %s\n", emp.getBirthday()));
        sb.append("\n");
        sb.append(String.format("===== Cutoff Date: %s 1 to 15 =====\n", monthName));
        sb.append(String.format("Total Hours Worked: %s\n", firstHalf));
        sb.append(String.format("Gross Salary: %s\n", gross1));
        sb.append(String.format("Net Salary: %s\n", gross1));
        sb.append("\n");
        sb.append(String.format("==== Cutoff Date: %s 16 to %d ====\n", monthName, monthDays));
        sb.append(String.format("Total Hours Worked: %s\n", secondHalf));
        sb.append(String.format("Gross Salary: %s\n", gross2));
        sb.append("Deductions\n");
        sb.append(String.format("    SSS: %s\n", sss));
        sb.append(String.format("    PhilHealth: %s\n", philhealth));
        sb.append(String.format("    Pag-IBIG: %s\n", pagibig));
        sb.append(String.format("    Tax: %s\n", tax));
        sb.append(String.format("    Total Deductions: %s\n", totalDeductions));
        sb.append(String.format("Net Salary: %s\n", Math.max(0, gross2 - totalDeductions)));
        sb.append("\n");
    }
}
