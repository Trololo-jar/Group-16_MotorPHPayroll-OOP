package com.comprog2.filehandler;

import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads CSV files and converts each row into model objects.
 */
public class CSVHandler {

    // Attendance CSV column indexes.
    private static final int COL_EMP_NO = 0;
    private static final int COL_DATE = 3;
    private static final int COL_LOGIN = 4;
    private static final int COL_LOGOUT = 5;

    /**
     * Loads employee records from CSV into Employee objects.
     *
     * Expected columns used:
     * 0 = employee number, 1 = last name, 2 = first name, 3 = birthday, 18 = hourly rate.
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

                // Handles commas that appear inside quoted values.
                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                Employee emp = new Employee(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        Double.parseDouble(data[18])
                );
                employees.add(emp);
            }
        } catch (Exception e) {
            System.out.println("Error reading employee file.");
            e.printStackTrace();
        }

        return employees;
    }

    /**
     * Loads attendance records from CSV into Attendance objects.
     */
    public static List<Attendance> loadAttendance(String attFile) {
        List<Attendance> records = new ArrayList<>();
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");

        try (BufferedReader br = new BufferedReader(new FileReader(attFile))) {
            br.readLine(); // Skip header row.
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                String empNo = data[COL_EMP_NO];
                String[] dateParts = data[COL_DATE].split("/");

                int month = Integer.parseInt(dateParts[0]);
                int day = Integer.parseInt(dateParts[1]);
                int year = Integer.parseInt(dateParts[2]);

                LocalTime login = LocalTime.parse(data[COL_LOGIN].trim(), timeFormat);
                LocalTime logout = LocalTime.parse(data[COL_LOGOUT].trim(), timeFormat);

                records.add(new Attendance(empNo, month, day, year, login, logout));
            }
        } catch (Exception e) {
            System.out.println("Error loading attendance file.");
            e.printStackTrace();
        }

        return records;
    }
}
