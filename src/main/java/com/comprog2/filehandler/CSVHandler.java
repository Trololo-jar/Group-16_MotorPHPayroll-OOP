package com.comprog2.filehandler;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;
import com.comprog2.util.DialogUtils;

/**
 * Reads CSV files and converts each row into model objects.
 */
public class CSVHandler {

    // Attendance CSV column indexes.
    private static final int COL_EMP_NO = 0;
    private static final int COL_DATE = 3;
    private static final int COL_LOGIN = 4;
    private static final int COL_LOGOUT = 5;
    private static final int EMPLOYEE_HOURLY_RATE_COLUMN = 18;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm");

    /**
     * Loads employee records from the configured CSV file path.
     * <p>
     * Valid rows are parsed into {@link Employee} objects. Rows with missing fields
     * or invalid hourly rates are skipped with user-visible warnings.
     *
     * @param empFile the employee CSV file path
     * @return the list of successfully parsed employee objects
     */
    public static List<Employee> loadEmployees(String empFile) {
        List<Employee> employees = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(empFile))) {
            br.readLine(); // Skip header row.
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = parseCsvLine(line);
                if (data.length <= EMPLOYEE_HOURLY_RATE_COLUMN) {
                    DialogUtils.showError(null,
                            "Skipping invalid employee record: missing fields.",
                            "Employee CSV Warning");
                    continue;
                }

                try {
                    double hourlyRate = Double.parseDouble(data[EMPLOYEE_HOURLY_RATE_COLUMN].replaceAll("[\",]", "").trim());
                    Employee emp = new Employee(
                            data[0].trim(),
                            data[1].trim(),
                            data[2].trim(),
                            data[3].trim(),
                            hourlyRate
                    );
                    employees.add(emp);
                } catch (NumberFormatException e) {
                    DialogUtils.showError(null,
                            "Skipping employee record with invalid hourly rate: " + data[0],
                            "Employee CSV Warning");
                }
            }
        } catch (FileNotFoundException e) {
            DialogUtils.showError(null,
                    "Employee file not found: " + empFile,
                    "File Not Found");
        } catch (IOException e) {
            DialogUtils.showError(null,
                    "Unable to read employee file: " + e.getMessage(),
                    "Read Error");
        }

        return employees;
    }

    /**
     * Loads attendance records from the configured CSV file path.
     * <p>
     * Each valid row is converted into an {@link Attendance} object including
     * employee number, date, login time, and logout time.
     * Rows with invalid formatting are skipped and reported.
     *
     * @param attFile the attendance CSV file path
     * @return the list of successfully parsed attendance records
     */
    public static List<Attendance> loadAttendance(String attFile) {
        List<Attendance> records = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(attFile))) {
            br.readLine(); // Skip header row.
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = parseCsvLine(line);
                if (data.length <= COL_LOGOUT) {
                    DialogUtils.showError(null,
                            "Skipping invalid attendance record: missing fields.",
                            "Attendance CSV Warning");
                    continue;
                }

                try {
                    String empNo = data[COL_EMP_NO].trim();
                    String[] dateParts = data[COL_DATE].trim().split("/");
                    if (dateParts.length != 3) {
                        throw new IllegalArgumentException("Invalid date format");
                    }

                    int month = Integer.parseInt(dateParts[0]);
                    int day = Integer.parseInt(dateParts[1]);
                    int year = Integer.parseInt(dateParts[2]);
                    LocalTime login = LocalTime.parse(data[COL_LOGIN].trim(), TIME_FORMAT);
                    LocalTime logout = LocalTime.parse(data[COL_LOGOUT].trim(), TIME_FORMAT);

                    records.add(new Attendance(empNo, month, day, year, login, logout));
                } catch (NumberFormatException e) {
                    DialogUtils.showError(null,
                            "Skipping attendance row with invalid number format: " + e.getMessage(),
                            "Attendance CSV Warning");
                } catch (DateTimeParseException e) {
                    DialogUtils.showError(null,
                            "Skipping attendance row with invalid time format: " + e.getMessage(),
                            "Attendance CSV Warning");
                } catch (IllegalArgumentException e) {
                    DialogUtils.showError(null,
                            "Skipping attendance row with invalid data: " + e.getMessage(),
                            "Attendance CSV Warning");
                }
            }
        } catch (FileNotFoundException e) {
            DialogUtils.showError(null,
                    "Attendance file not found: " + attFile,
                    "File Not Found");
        } catch (IOException e) {
            DialogUtils.showError(null,
                    "Unable to read attendance file: " + e.getMessage(),
                    "Read Error");
        }

        return records;
    }

    /**
     * Splits a CSV line into fields while preserving quoted values.
     *
     * @param line the raw CSV line from the CSV file
     * @return an array of fields parsed from the line
     */
    private static String[] parseCsvLine(String line) {
        return line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
    }
    public static boolean saveEmployees(String empFile, List<Employee> employees) {
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(empFile)))) {
            writer.println(EMPLOYEE_CSV_HEADER);
            for (Employee employee : employees) {
                writer.println(buildEmployeeCsvLine(employee));
            }
            return true;
        } catch (IOException e) {
            DialogUtils.showError(null,
                    "Unable to save employee file: " + e.getMessage(),
                    "Save Error");
            return false;
        }
    }

    private static String buildEmployeeCsvLine(Employee emp) {
        return String.join(",",
                escapeCsvField(emp.getEmpNo()),
                escapeCsvField(emp.getLastName()),
                escapeCsvField(emp.getFirstName()),
                escapeCsvField(emp.getBirthday()),
                "", "", "", "", "", "", "", "", "", "", "", "", "", "",
                escapeCsvField(String.format("%.2f", emp.getHourlyRate()))
        );
    }

    private static String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        String escaped = field.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private static final String EMPLOYEE_CSV_HEADER = "Employee #,Last Name,First Name,Birthday,Address,Phone Number,SSS #,Philhealth #,TIN #,Pag-ibig #,Status,Position,Immediate Supervisor,Basic Salary,Rice Subsidy,Phone Allowance,Clothing Allowance,Gross Semi-monthly Rate,Hourly Rate";}
