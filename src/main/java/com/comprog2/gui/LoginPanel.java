package com.comprog2.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.comprog2.model.UserRole;
import com.comprog2.service.AuthenticationService;
import com.comprog2.util.DialogUtils;
import com.comprog2.util.ValidationUtils;

public class LoginPanel extends JPanel {

    private final AppFrame appFrame;
    private final AuthenticationService authenticationService;

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel messageLabel;

    public LoginPanel(AppFrame appFrame) {

        this.appFrame = appFrame;
        this.authenticationService = new AuthenticationService();

        setLayout(new BorderLayout(0, 24));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        setBackground(new Color(248, 250, 252));

        JLabel title =
                new JLabel("MOTOR PH PAYROLL", SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(16, 86, 154));

        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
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

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(event -> handleLogin());

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(loginButton, gbc);

        add(form, BorderLayout.CENTER);

        messageLabel =
                new JLabel("Enter credentials and press Login.");

        add(messageLabel, BorderLayout.SOUTH);
    }

    private void handleLogin() {

        String username =
                ValidationUtils.normalizeText(usernameField.getText());

        char[] password = passwordField.getPassword();

        try {
            if (ValidationUtils.isBlank(username)) {
                DialogUtils.showError(
                        this,
                        "Username is required.",
                        "Login Required"
                );
                return;
            }

            if (password == null || password.length == 0) {
                DialogUtils.showError(
                        this,
                        "Password is required.",
                        "Login Required"
                );
                return;
            }

            UserRole role =
                    authenticationService.authenticate(username, password);

            if (role == null) {
                DialogUtils.showError(
                        this,
                        "Incorrect username or password.",
                        "Login Failed"
                );

                messageLabel.setText("Login failed. Please try again.");
                return;
            }

            if (role == UserRole.PAYROLL_STAFF) {
                clearFields();
                appFrame.showPayrollScreen();
                return;
            }

            verifyEmployeeNumber();

        } finally {
            Arrays.fill(password, '0');
        }
    }

    private void verifyEmployeeNumber() {

        String employeeNumber = JOptionPane.showInputDialog(
                this,
                "Enter your employee number:",
                "Employee Verification",
                JOptionPane.QUESTION_MESSAGE
        );

        if (employeeNumber == null) {
            return;
        }

        employeeNumber =
                ValidationUtils.normalizeText(employeeNumber);

        if (!ValidationUtils.isValidEmployeeId(employeeNumber)) {
            DialogUtils.showError(
                    this,
                    "Enter a valid numeric employee number.",
                    "Invalid Employee Number"
            );
            return;
        }

        if (appFrame.getContext()
                .getEmployeeController()
                .findByEmpNo(employeeNumber) == null) {

            DialogUtils.showError(
                    this,
                    "Employee number not found.",
                    "Verification Failed"
            );
            return;
        }

        clearFields();
        appFrame.showEmployeeScreen(employeeNumber);
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        messageLabel.setText("Enter credentials and press Login.");
    }
    
}