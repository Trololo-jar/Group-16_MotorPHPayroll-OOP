package com.comprog2.main;
import com.comprog2.model.Attendance; //import attendance model
import com.comprog2.model.Employee; // import employee model
import com.comprog2.filehandler.CSVHandler;
import com.comprog2.controller.PayrollController; // import PayrollController and find all methods reference this


// ===== IMPORTS =====

// Scanner allows user input from keyboard
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

//commit test 1
//commit test 2

// ===== MAIN CLASS =====
// declare a PayrollSystem
// all program logic exists inside this class

// moved to another class Attendance
////Parsing the CSV used for the Payroll and EMployee Info
//class Attendance {
//    String empNo;
//    int month;
//    int day;
//    int year;
//    LocalTime login;
//    LocalTime logout;
//    
//    public Attendance(String empNo, int month, int day, int year, LocalTime login, LocalTime logout) {
//        this.empNo = empNo;
//        this.month = month;
//        this.day = day;
//        this.year = year;
//        this.login = login;
//        this.logout = logout;
//    }
//}

public class MotorphPayrollSystem {
    
    // ==== GLOBAL VARIABLES ====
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
 
    
    // helper method for processing payroll for employee
    // for one employee across multiple months
    // finds employee using employee number
    // Change Employee reference
    public static Employee getEmployeeData(List<Employee> employees, String empNo) {
        //Update reference
        for (Employee emp : employees) {
            if (emp.getEmpNo().equals(empNo)) {
                return emp; // need to find String referenced by this emp.
            }
        }
        return null; // employee not found
    }

    // ==== MAIN PROGRAM ====
    // execution of the Java program starts here
    // Dont forget to change employee references here
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        // changed reference from String[] to Employee
        // Change reference since we  separate the file handler to CSVHandler.java
        List<Employee> employees = CSVHandler.loadEmployees(EMP_FILE); 
        List<Attendance> attendanceRecords = CSVHandler.loadAttendance(ATT_FILE);
        while (true) {    
            System.out.println("===========MOTORPH LOGIN===========");
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();

            System.out.print("Password: ");
            String password = scanner.nextLine().trim();

            if (authenticate(username, password)) {
                System.out.println("Login Successful!");// show success message

                // continue to employee menu if employee logs in
                if (username.equals("employee")) {
                    handleEmployeeFlow(scanner, employees);
                    return;
                }
                // continue to payroll menu if payroll staff logs in
                else if (username.equals("payroll_staff")) {
                    handlePayrollFlow(scanner, employees, attendanceRecords);
                    return;
                }
            } else {
                System.out.println("Incorrect username or password"); // show error message
            }
        }
    }
 
    private static boolean authenticate(String username, String password) {
        return (username.equals("employee") && password.equals("12345")) ||
               (username.equals("payroll_staff") && password.equals("12345"));
    }
    
    //Helper method to validate input for choices for menu options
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
    
    //DISPLAY FOR EMPLOYEE FLOW
    public static void handleEmployeeFlow(Scanner scanner, List<Employee> employees) {

        // Employee ID validation loop
        String empNo;
        Employee emp;
        System.out.println("===================================");    
        while (true) {
            System.out.print("Enter Employee Number: ");
            empNo = scanner.nextLine();

            emp = getEmployeeData(employees, empNo);

            if (emp != null) {
                break; // valid employee found
            } else {
                System.out.println("Invalid employee number. Please try again.");
            }
        }

        // ✅ Display employee details
        System.out.println("===================================");
//        System.out.println("Employee # : " + emp[0]);
//        System.out.println("Employee Name : " + emp[1] + ", " + emp[2]);
//        System.out.println("Birthday : " + emp[3]);
        //Update print
        System.out.println("Employee # : " + emp.getEmpNo());
        System.out.println("Employee Name : " + emp.getLastName()+ ", "+ emp.getFirstName());
        System.out.println("Employee Birthday : " + emp.getBirthday());

    }  
    
    //DISPLAY FOR PAYROLL STAFF FLOW
    public static void handlePayrollFlow(Scanner scanner, List<Employee> employees, List<Attendance> records) {
        while(true) {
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
                //Change to Employee emp
                Employee emp;
                System.out.println("===================================");
                while (true) {
                    System.out.print("Enter Employee Number: ");
                    empNo = scanner.nextLine();

                    emp = getEmployeeData(employees, empNo);

                    if (emp != null) {
                        break; // valid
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
