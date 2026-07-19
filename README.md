# MotorPH Payroll System

## Login Credentials

Please input the following login credentials:

### Employee Account

```text
Username: employee
Password: 12345
```

### Payroll Staff Account

```text
Username: payroll_staff
Password: 12345
```

---

# System Overview

The application reads employee and attendance data from CSV files and performs automated payroll computation. Depending on the user role, the system provides access either to employee information viewing or payroll processing functions.

Users are required to log in before accessing the system:

- Employee login (`employee`) allows viewing of employee details.
- Payroll staff login (`payroll_staff`) enables payroll computation and processing.
- Default password for both accounts: `12345`

---

# Employee Functions

After successful login, employees may enter their employee number to view stored personal information retrieved from the employee database.

The system displays:

- Employee Number
- Employee Name
- Birthday

---

# Payroll Processing

Payroll staff are provided with options to process payroll for:

- A single employee
- All employees in the system

Payroll computation covers the period from **June to December 2024**.

The payroll module automatically computes:

- Total hours worked
- Gross salary per cut-off
- Government deductions
- Net salary per cut-off

---

# Attendance Processing

Attendance information is obtained from:

```text
attendance_record.csv
```

Employee working hours are evaluated using the following rules:

- Standard working hours: 8 hours per day
- Login before 8:10 AM counts as a full work shift
- One-hour lunch break deduction when applicable
- Maximum credited hours per day: 8 hours

---

# Payroll Computation Method

Employee salary is calculated using the formula:

```text
Hourly Rate = Monthly Salary ÷ 21 Working Days ÷ 8 Hours
```

Payroll is divided into two cut-off periods:

- First Cut-Off: Day 1–15
- Second Cut-Off: Day 16–End of Month

Mandatory deductions automatically applied include:

- SSS Contribution
- PhilHealth Contribution (Employee Share)
- Pag-IBIG Contribution
- Withholding Tax

---

# CSV File Handling

The system relies on the following files:

```text
employee_details.csv
attendance_record.csv
```

### CSV Handling Includes

- Support for quoted fields
- Skipping invalid or empty rows
- Prevention of processing errors caused by incomplete data

---

# System Requirements

To run the program, the following are required:

- Java 8 or higher
- Maven
- Apache NetBeans IDE

---

# Running the Program

## Using Apache NetBeans IDE

1. Open Apache NetBeans IDE
2. Open the `MotorphPayrollSystem` project
3. Right-click the project
4. Select `Run Project`

---

## Using Terminal

```bash
mvn clean compile
mvn exec:java
```

---

# Error Handling

The system includes validation mechanisms to handle:

- Invalid employee numbers
- Missing CSV entries
- Incorrect login credentials
- Empty or malformed attendance records

# Test Case Document
Test case document from Group 14's peer testing with Group 22's MotorPH Payroll System, including feedback and recommendations. 
See file links below.
- [Original Test Case Document](https://docs.google.com/spreadsheets/d/1v0AkK0OOLKnwX7HBEZLr4-0Fj8xXUc6w/edit?usp=sharing&ouid=108180249762585218509&rtpof=true&sd=true)
- [Git Repository (Group 14 - MotorPH Payroll CP2)](https://github.com/MorsCodeee/MotorPHPayroll_CP2_Group14)
