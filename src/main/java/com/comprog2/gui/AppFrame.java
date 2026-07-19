package com.comprog2.gui;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import com.comprog2.main.ApplicationContext;

public class AppFrame extends JFrame {

    public static final String LOGIN_SCREEN = "login";
    public static final String EMPLOYEE_SCREEN = "employee";
    public static final String PAYROLL_SCREEN = "payroll";

    private final ApplicationContext context;

    private final CardLayout cardLayout;
    private final JPanel cardPanel;

    private final LoginPanel loginPanel;
    private final EmployeeDashboardPanel employeeDashboardPanel;
    private final PayrollDashboardPanel payrollDashboardPanel;

    public AppFrame(ApplicationContext context) {

        this.context = context;

        setTitle("MotorPH Payroll System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        loginPanel = new LoginPanel(this);

        employeeDashboardPanel =
                new EmployeeDashboardPanel(this, context);

        payrollDashboardPanel =
                new PayrollDashboardPanel(this, context);

        cardPanel.add(loginPanel, LOGIN_SCREEN);
        cardPanel.add(employeeDashboardPanel, EMPLOYEE_SCREEN);
        cardPanel.add(payrollDashboardPanel, PAYROLL_SCREEN);

        add(cardPanel);

        showLoginScreen();
    }

    public ApplicationContext getContext() {
        return context;
    }

    public void showLoginScreen() {
        cardLayout.show(cardPanel, LOGIN_SCREEN);
    }

    public void showEmployeeScreen(String employeeNumber) {
        employeeDashboardPanel.loadEmployee(employeeNumber);
        cardLayout.show(cardPanel, EMPLOYEE_SCREEN);
    }

    public void showPayrollScreen() {
        payrollDashboardPanel.resetScreen();
        cardLayout.show(cardPanel, PAYROLL_SCREEN);
    }

    public void logout() {
        loginPanel.clearFields();
        employeeDashboardPanel.clearScreen();
        payrollDashboardPanel.resetScreen();
        showLoginScreen();
    }
}