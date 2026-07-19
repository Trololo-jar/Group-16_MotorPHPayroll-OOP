package com.comprog2.main;

import java.util.List;
import java.util.Scanner;

import javax.swing.SwingUtilities;

import com.comprog2.controller.PayrollController;
import com.comprog2.gui.AppFrame;
import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

/**
 * Application entry point and shared constants.
 *
 * Current run time path:
 * - main() starts the Swing GUI (LoginGUI).
 *
 * Legacy console helper methods are retained below for reference/reuse.
 */
public class MotorphPayrollSystem {

    // Shared file locations and column index constants.
    public static final String EMP_FILE = "src\\main\\java\\com\\comprog2\\employee_details.csv";
    public static final String ATT_FILE = "src\\main\\java\\com\\comprog2\\attendance_record.csv";
    public static final int YEAR = 2024;
    public static final int COL_EMP_NO = 0;
    public static final int COL_LAST_NAME = 1;
    public static final int COL_FIRST_NAME = 2;
    public static final int COL_BIRTHDAY = 3;
    public static final int COL_HOURLY_RATE = 18;
    public static final int COL_DATE = 3;
    public static final int COL_LOGIN = 4;
    public static final int COL_LOGOUT = 5;

    // Finds one employee by employee number.
    public static Employee getEmployeeData(List<Employee> employees, String empNo) {
        for (Employee emp : employees) {
            if (emp.getEmpNo().equals(empNo)) {
                return emp;
            }
        }
        return null;
    }

    // Starts the Swing GUI on the Event Dispatch Thread.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        ApplicationContext context =
                new ApplicationContext(
                        EMP_FILE,
                        ATT_FILE
                );

        AppFrame frame = new AppFrame(context);
        frame.setVisible(true);
    });
    }

    // Legacy console login checker (not used by current GUI flow).
    private static boolean authenticate(String username, String password) {
        return (username.equals("employee") && password.equals("12345"))
                || (username.equals("payroll_staff") && password.equals("12345"));
    }

    // Legacy console input helper: keeps asking until a valid number in range is entered.
    public static int getMenuChoice(Scanner scanner, int min, int max) {
        int choice;

        while (true) {
            System.out.print("Enter Choice: ");

            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();

                if (choice >= min && choice <= max) {
                    return choice;
                } else {
                    System.out.println("Invalid option. Please enter a number between " + min + " and " + max + ".");
                }
            } else {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    // Legacy console flow for employee view.
    public static void handleEmployeeFlow(Scanner scanner, List<Employee> employees) {
        String empNo;
        Employee emp;

        System.out.println("===================================");
        while (true) {
            System.out.print("Enter Employee Number: ");
            empNo = scanner.nextLine();

            emp = getEmployeeData(employees, empNo);
            if (emp != null) {
                break;
            } else {
                System.out.println("Invalid employee number. Please try again.");
            }
        }

        System.out.println("===================================");
        System.out.println("Employee # : " + emp.getEmpNo());
        System.out.println("Employee Name : " + emp.getLastName() + ", " + emp.getFirstName());
        System.out.println("Employee Birthday : " + emp.getBirthday());
    }

    // Legacy console flow for payroll staff actions.
    public static void handlePayrollFlow(Scanner scanner, List<Employee> employees, List<Attendance> records) {
        while (true) {
            System.out.println("===================================");
            System.out.println("[1] Process Payroll");
            System.out.println("[2] Exit Program");

            int choice = getMenuChoice(scanner, 1, 2);
            if (choice == 2) {
                System.out.println("===================================");
                System.out.println("Exiting program...");
                break;
            }

            System.out.println("===================================");
            System.out.println("[1] One Employee");
            System.out.println("[2] All Employees");
            System.out.println("[3] Exit Program");

            int subChoice = getMenuChoice(scanner, 1, 3);
            if (subChoice == 3) {
                System.out.println("===================================");
                System.out.println("Exiting program...");
                break;
            }

            if (subChoice == 1) {
                String empNo;
                Employee emp;

                System.out.println("===================================");
                while (true) {
                    System.out.print("Enter Employee Number: ");
                    empNo = scanner.nextLine();

                    emp = getEmployeeData(employees, empNo);
                    if (emp != null) {
                        break;
                    } else {
                        System.out.println("Employee number does not exist. Please try again.");
                    }
                }

                PayrollController.processPayrollForEmployee(emp, records);
            }

            if (subChoice == 2) {
                PayrollController.processPayrollForAllEmployees(employees, records);
            }
        }
    }
}
