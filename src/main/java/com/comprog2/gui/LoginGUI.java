package com.comprog2.gui;

import com.comprog2.filehandler.CSVHandler;
import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;
import com.comprog2.service.AuthService;
import com.comprog2.service.EmployeeService;
import com.comprog2.service.PayrollReportService;
import com.comprog2.service.UserRole;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

import static com.comprog2.main.MotorphPayrollSystem.ATT_FILE;
import static com.comprog2.main.MotorphPayrollSystem.EMP_FILE;

/**
 * GUI layer for login, employee lookup, and payroll report viewing.
 * Business rules are delegated to service classes.
 */
public class LoginGUI extends JFrame {

    // Data and services used by button actions.
    private final List<Employee> employees;
    private final AuthService authService;
    private final EmployeeService employeeService;
    private final PayrollReportService payrollReportService;

    // Swing components for the different screens.
    private CardLayout cards;
    private JPanel cardPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField empNoFieldEmployee;
    private JTextArea outputAreaEmployee;
    private JTextField empNoFieldPayroll;
    private JTextArea outputAreaPayroll;
    private JLabel loggedInAsLabel;

    // Builds the main window and loads CSV data needed by the UI.
    public LoginGUI() {
        setTitle("MotorPH Payroll System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        employees = CSVHandler.loadEmployees(EMP_FILE);
        List<Attendance> attendanceRecords = CSVHandler.loadAttendance(ATT_FILE);

        authService = new AuthService();
        employeeService = new EmployeeService(employees);
        payrollReportService = new PayrollReportService(attendanceRecords);

        initComponents();
    }

    // Creates the card layout and registers all screens.
    private void initComponents() {
        cards = new CardLayout();
        cardPanel = new JPanel(cards);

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

        JLabel title = new JLabel("MotorPH Payroll Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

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

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> onLogin());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Creates the employee screen for viewing basic personal details.
    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        loggedInAsLabel = new JLabel("", SwingConstants.LEFT);
        loggedInAsLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(loggedInAsLabel, BorderLayout.NORTH);

        JPanel topForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topForm.add(new JLabel("Employee Number:"));
        empNoFieldEmployee = new JTextField(16);
        topForm.add(empNoFieldEmployee);
        JButton viewButton = new JButton("View Details");
        viewButton.addActionListener(e -> displayEmployeeDetails());
        topForm.add(viewButton);
        panel.add(topForm, BorderLayout.CENTER);

        outputAreaEmployee = new JTextArea();
        outputAreaEmployee.setEditable(false);
        outputAreaEmployee.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(outputAreaEmployee);
        scroll.setPreferredSize(new Dimension(660, 340));
        panel.add(scroll, BorderLayout.SOUTH);

        JButton backButton = new JButton("Logout");
        backButton.addActionListener(e -> logout());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(backButton);
        panel.add(footer, BorderLayout.AFTER_LAST_LINE);

        return panel;
    }

    // Creates the payroll staff screen for payroll processing actions.
    private JPanel createPayrollPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Payroll Staff Dashboard", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);

        JPanel actionPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        actionPanel.add(new JLabel("Employee Number (for one-employee payroll):"), gbc);

        gbc.gridx = 1;
        empNoFieldPayroll = new JTextField(16);
        actionPanel.add(empNoFieldPayroll, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JButton oneEmpButton = new JButton("Process One Employee");
        oneEmpButton.addActionListener(e -> displayPayrollForOne());
        actionPanel.add(oneEmpButton, gbc);

        gbc.gridx = 1;
        JButton allEmpButton = new JButton("Process All Employees");
        allEmpButton.addActionListener(e -> displayPayrollForAll());
        actionPanel.add(allEmpButton, gbc);

        panel.add(actionPanel, BorderLayout.CENTER);

        outputAreaPayroll = new JTextArea();
        outputAreaPayroll.setEditable(false);
        outputAreaPayroll.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(outputAreaPayroll);
        scroll.setPreferredSize(new Dimension(660, 320));
        panel.add(scroll, BorderLayout.SOUTH);

        JButton backButton = new JButton("Logout");
        backButton.addActionListener(e -> logout());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(backButton);
        panel.add(footer, BorderLayout.AFTER_LAST_LINE);

        return panel;
    }

    // Handles login button click and routes user to the correct dashboard.
    private void onLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        UserRole role = authService.authenticate(username, password);
        if (role == null) {
            JOptionPane.showMessageDialog(this, "Incorrect username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (role == UserRole.EMPLOYEE) {
            loggedInAsLabel.setText("Logged in as Employee");
            empNoFieldEmployee.setText("");
            outputAreaEmployee.setText("");
            cards.show(cardPanel, "employee");
        } else if (role == UserRole.PAYROLL_STAFF) {
            loggedInAsLabel.setText("Logged in as Payroll Staff");
            empNoFieldPayroll.setText("");
            outputAreaPayroll.setText("");
            cards.show(cardPanel, "payroll");
        }

        usernameField.setText("");
        passwordField.setText("");
    }

    // Clears login fields and goes back to login screen.
    private void logout() {
        usernameField.setText("");
        passwordField.setText("");
        cards.show(cardPanel, "login");
    }

    // Finds and displays selected employee's basic details.
    private void displayEmployeeDetails() {
        String empNo = empNoFieldEmployee.getText().trim();
        if (empNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an employee number.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = employeeService.findByEmpNo(empNo);
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "Employee number not found.", "Lookup Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Employee Number: ").append(emp.getEmpNo()).append("\n");
        sb.append("Name: ").append(emp.getLastName()).append(", ").append(emp.getFirstName()).append("\n");
        sb.append("Birthday: ").append(emp.getBirthday()).append("\n");
        sb.append(String.format("Hourly Rate: %.2f\n", emp.getHourlyRate()));
        sb.append("\n");
        sb.append("Use the payroll staff login to process payroll reports.\n");

        outputAreaEmployee.setText(sb.toString());
    }

    // Processes payroll report for one employee number.
    private void displayPayrollForOne() {
        String empNo = empNoFieldPayroll.getText().trim();
        if (empNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an employee number.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = employeeService.findByEmpNo(empNo);
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "Employee number not found.", "Lookup Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        outputAreaPayroll.setText(payrollReportService.buildPayrollReport(emp));
    }

    // Processes payroll reports for all employees.
    private void displayPayrollForAll() {
        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No employee data is available.", "Data Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Employee emp : employees) {
            sb.append(payrollReportService.buildPayrollReport(emp));
            sb.append("\n=======================================================\n\n");
        }

        outputAreaPayroll.setText(sb.toString());
    }
}
