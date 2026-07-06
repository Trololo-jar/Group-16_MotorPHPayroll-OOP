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
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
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
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

import com.comprog2.controller.EmployeeController;
import com.comprog2.controller.PayrollController;
import com.comprog2.controller.PayrollSummaryController;
import com.comprog2.filehandler.CSVHandler;
import static com.comprog2.main.MotorphPayrollSystem.ATT_FILE;
import static com.comprog2.main.MotorphPayrollSystem.EMP_FILE;
import static com.comprog2.main.MotorphPayrollSystem.YEAR;
import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;
import com.comprog2.service.SalaryComputationModule;
import com.comprog2.util.DialogUtils;
import com.comprog2.util.ValidationUtils;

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
    private static final char[] DEFAULT_PASSWORD = {'1', '2', '3', '4', '5'};

    private static final String[] MONTH_NAMES = {
            "", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };
    
    // Handles employee record management actions.
    private final EmployeeController employeeController;
    
    // Data used by the GUI.
    private final List<Employee> employees;
    private final Map<String, Employee> employeeById;
    private final List<Attendance> attendanceRecords;

    // Shared navigation components.
    private CardLayout cards;
    private JPanel cardPanel;
    private CardLayout payrollModeLayout;
    private JPanel payrollModeContent;

    // Login components.
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel loginMessageLabel;

    // Employee UI components.
    private JTextField empNoFieldEmployee;
    private JTextField nameFieldEmployee;
    private JTextField birthdayFieldEmployee;
    private JTextField hourlyRateFieldEmployee;
    private JTextField payCoverageFieldEmployee;
    private JButton showComputationButton;
    private JLabel loggedInAsLabel;
    private Employee selectedEmployeeProfile;

    // Payroll dashboard components.
    private JTextField empNoFieldPayroll;
    private JTextField empNameFieldPayroll;
    private JTextField payCoverageFieldPayroll;
    private JLabel payrollStatusLabel;
    private JTextArea outputAreaPayroll;
    private JTextArea allOutputAreaPayroll;
    private UserRole currentRole;
    private String loggedInEmployeeNo;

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

        @Override
        public Insets getBorderInsets(java.awt.Component c, Insets insets) {
            insets.top = 4;
            insets.left = 8;
            insets.bottom = 6;
            insets.right = 8;
            return insets;
        }
    }

    /**
     * Constructs the login and payroll GUI, loads data from CSV files, and prepares the main window.
     */
    public LoginGUI() {
        setTitle("MotorPH Payroll System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setResizable(false);

        employees = CSVHandler.loadEmployees(EMP_FILE);
        employeeById = employees.stream()
                .collect(Collectors.toMap(Employee::getEmpNo, emp -> emp, (existing, duplicate) -> existing));
        attendanceRecords = CSVHandler.loadAttendance(ATT_FILE);
        
         // Initialize employee management controller
        employeeController = new EmployeeController(
                employees,
                employeeById,
                EMP_FILE
        );
        
        setResizable(true);
        initComponents();
    }

    /**
     * Initializes the window content using a card panel and registers each screen.
     */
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

    /**
     * Builds the login screen with username, password, and a login button.
     *
     * @return the login panel component
     */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 24));
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        panel.setBackground(new Color(248, 250, 252));

        JLabel title = new JLabel("MOTOR PH PAYROLL", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(16, 86, 154));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        // Center form area for username and password.
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setToolTipText("Enter your username: employee or payroll_staff");
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setToolTipText("Enter your password.");
        form.add(passwordField, gbc);

        // Login button triggers credential checking.
        JButton loginButton = new JButton("Login");
        loginButton.setMnemonic(KeyEvent.VK_L);
        loginButton.addActionListener(e -> onLogin());
        getRootPane().setDefaultButton(loginButton);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        form.add(loginButton, gbc);

        panel.add(form, BorderLayout.CENTER);

        loginMessageLabel = new JLabel("Enter credentials and press Login.");
        loginMessageLabel.setForeground(Color.DARK_GRAY);
        loginMessageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.add(loginMessageLabel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Builds the employee details panel for logged-in employees.
     *
     * @return the employee profile panel component
     */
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

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        profileBox.add(new JLabel("Pay Coverage:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        payCoverageFieldEmployee = new JTextField(22);
        payCoverageFieldEmployee.setEditable(false);
        payCoverageFieldEmployee.setText("June - December 2024");
        profileBox.add(payCoverageFieldEmployee, gbc);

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

    /**
     * Builds the payroll dashboard panel for payroll staff actions and output.
     *
     * @return the payroll dashboard panel component
     */
    private JPanel createPayrollPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setBackground(new Color(248, 250, 252));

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
        panel.add(topSectionPanel, BorderLayout.NORTH);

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
        panel.add(payrollModeContent, BorderLayout.CENTER);

        JPanel footerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        footerActions.add(logoutButton);
        panel.add(footerActions, BorderLayout.SOUTH);

        payrollModeLayout.show(payrollModeContent, "single");
        return panel;
    }

    /**
     * Handles the login button action, authenticates credentials, and routes the user
     * to either the employee panel or payroll dashboard.
     */
    private void onLogin() {
        String username = ValidationUtils.normalizeText(usernameField.getText());
        char[] password = passwordField.getPassword();

        if (ValidationUtils.isBlank(username)) {
            DialogUtils.showError(this, "Username is required.", "Login Required");
            loginMessageLabel.setText("Please enter your username.");
            Arrays.fill(password, '0');
            return;
        }

        if (password == null || password.length == 0) {
            DialogUtils.showError(this, "Password is required.", "Login Required");
            loginMessageLabel.setText("Please enter your password.");
            return;
        }

        UserRole role = authenticate(username, password);
        Arrays.fill(password, '0');

        if (role == null) {
            DialogUtils.showError(this, "Incorrect username or password.", "Login Failed");
            loginMessageLabel.setText("Login failed. Please try again.");
            passwordField.setText("");
            return;
        }

        loginMessageLabel.setText("Login successful.");

        if (role == UserRole.EMPLOYEE) {
            String accountEmpNo = promptEmployeeNumberVerification();
            if (accountEmpNo == null) {
                usernameField.setText("");
                passwordField.setText("");
                cards.show(cardPanel, "login");
                return;
            }

            currentRole = UserRole.EMPLOYEE;
            loggedInEmployeeNo = accountEmpNo;
            loggedInAsLabel.setText("Logged in as Employee");
            clearEmployeeProfile();
            loadEmployeeProfile();
            cards.show(cardPanel, "employee");
        } else {
            currentRole = UserRole.PAYROLL_STAFF;
            loggedInEmployeeNo = null;
            empNoFieldPayroll.setText("");
            setPayrollOutput("");
            cards.show(cardPanel, "payroll");
        }

        usernameField.setText("");
        passwordField.setText("");
    }

    /**
     * Logs the current user out, clears session state, and returns to the login screen.
     */
    private void logout() {
        // End current session values.
        currentRole = null;
        loggedInEmployeeNo = null;
        usernameField.setText("");
        passwordField.setText("");
        if (outputAreaPayroll != null || allOutputAreaPayroll != null) {
            setPayrollOutput("");
        }
        if (empNoFieldPayroll != null) {
            empNoFieldPayroll.setText("");
        }
        if (empNameFieldPayroll != null) {
            empNameFieldPayroll.setText("");
        }
        if (payCoverageFieldPayroll != null) {
            payCoverageFieldPayroll.setText("June - December 2024");
        }
        if (payrollStatusLabel != null) {
            payrollStatusLabel.setText("Enter an employee number then choose an action.");
        }
        clearEmployeeProfile();
        cards.show(cardPanel, "login");
    }

    /**
     * Loads the selected employee's profile from cached data and updates the UI fields.
     * <p>
     * For employees, the profile is restricted to the logged-in employee number.
     */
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

        Employee emp = employeeController.findByEmpNo(empNo);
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
        hourlyRateFieldEmployee.setText(String.valueOf(emp.getHourlyRate()));
        showComputationButton.setEnabled(true);
    }

    /**
     * Displays a modal payroll computation dialog for the currently loaded employee.
     */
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

    /**
     * Generates and displays payroll information for a single employee number.
     */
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
        setPayrollOutput(report);
    }

    /**
     * Generates payroll reports for all employees and populates the output area.
     */
    private void displayPayrollForAll() {
        // Only payroll_staff can process all employees.
        if (!requirePayrollStaffAccess("Process Payroll (All Employees)")) {
            return;
        }

        if (employees.isEmpty()) {
            DialogUtils.showError(this,
                    "No employee data is available.",
                    "Data Error");
            return;
        }

        setPayrollStatus("Payroll processing started for all employees.");
        empNameFieldPayroll.setText("All employees");
        payCoverageFieldPayroll.setText("June - December 2024");
        setPayrollOutput("Processing payroll for all employees...\n");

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
        setPayrollOutput(buildCombinedPayrollReportForAllEmployees());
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
        setPayrollOutput(buildEmployeeDetails(emp));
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

            if (employeeById.containsKey(empNo)) {
                DialogUtils.showError(this,
                        "Employee number already exists. Use Update if you need to change existing records.",
                        "Duplicate Employee");
                continue;
            }

            Employee emp = new Employee(empNo, lastName, firstName, birthday, Double.parseDouble(hourlyRate));

            if (employeeController.createEmployee(emp)) {
                setPayrollStatus("Created employee " + empNo + ".");
                updatePayrollDetailFields(emp);
                setPayrollOutput(buildEmployeeDetails(emp));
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
                setPayrollOutput(buildEmployeeDetails(updated));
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
            setPayrollOutput("Employee " + empNo + " has been deleted.");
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
        if (payCoverageFieldEmployee != null) {
            payCoverageFieldEmployee.setText("");
        }
        if (showComputationButton != null) {
            showComputationButton.setEnabled(false);
        }
        if (loginMessageLabel != null) {
            loginMessageLabel.setText("Enter credentials and press Login.");
        }
    }

    /**
     * Ensures that the current user has payroll staff privileges before performing an action.
     *
     * @param actionName the name of the restricted action being requested
     * @return {@code true} if the current user is payroll staff; {@code false} otherwise
     */
    private boolean requirePayrollStaffAccess(String actionName) {
        if (currentRole == UserRole.PAYROLL_STAFF) {
            return true;
        }

        DialogUtils.showError(this,
                actionName + " is only accessible to payroll_staff.",
                "Access Denied");
        return false;
    }

    /**
     * Authenticates the supplied username and password against fixed credentials.
     *
     * @param username the entered username
     * @param password the entered password characters
     * @return the matched {@link UserRole}, or {@code null} if authentication fails
     */
    private UserRole authenticate(String username, char[] password) {
        if (password == null) {
            return null;
        }

        if (EMPLOYEE_USERNAME.equals(username) && Arrays.equals(DEFAULT_PASSWORD, password)) {
            return UserRole.EMPLOYEE;
        }
        if (PAYROLL_STAFF_USERNAME.equals(username) && Arrays.equals(DEFAULT_PASSWORD, password)) {
            return UserRole.PAYROLL_STAFF;
        }
        return null;
    }

    /**
     * Prompts the employee for their own employee number and validates it against loaded records.
     *
     * @return the validated employee number, or {@code null} when verification is cancelled
     */
    private String promptEmployeeNumberVerification() {
        while (true) {
            String enteredEmpNo = JOptionPane.showInputDialog(
                    this,
                    "Enter Employee Number",
                    "Employee Verification",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (enteredEmpNo == null) {
                if (DialogUtils.confirmYesNo(this,
                        "Return to the login page?",
                        "Verification Cancelled")) {
                    return null;
                }
                continue;
            }

            enteredEmpNo = ValidationUtils.normalizeText(enteredEmpNo);
            if (!ValidationUtils.isValidEmployeeId(enteredEmpNo)) {
                DialogUtils.showError(this,
                        "Employee number must contain only digits.",
                        "Input Required");
                continue;
            }

            if (employeeController.findByEmpNo(enteredEmpNo) != null) {
                return enteredEmpNo;
            }

            int option = JOptionPane.showOptionDialog(
                    this,
                    "Employee number not found.",
                    "Lookup Failed",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.ERROR_MESSAGE,
                    null,
                    new String[]{"Retry", "Return to Login"},
                    "Retry"
            );

            if (option != 0) {
                return null;
            }
        }
    }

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

    private void setPayrollOutput(String text) {
        if (outputAreaPayroll != null) {
            outputAreaPayroll.setText(text);
        }
        if (allOutputAreaPayroll != null) {
            allOutputAreaPayroll.setText(text);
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
        setPayrollOutput(sb.toString());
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

}
