package com.comprog2.main;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.comprog2.controller.EmployeeController;
import com.comprog2.filehandler.CSVHandler;
import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

public class ApplicationContext {

    private final List<Employee> employees;
    private final Map<String, Employee> employeeById;
    private final List<Attendance> attendanceRecords;
    private final EmployeeController employeeController;

    public ApplicationContext(String employeeFile, String attendanceFile) {

        employees = CSVHandler.loadEmployees(employeeFile);

        employeeById = employees.stream()
                .collect(Collectors.toMap(
                        Employee::getEmpNo,
                        employee -> employee,
                        (existing, duplicate) -> existing
                ));

        attendanceRecords = CSVHandler.loadAttendance(attendanceFile);

        employeeController = new EmployeeController(
                employees,
                employeeById,
                employeeFile
        );
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public Map<String, Employee> getEmployeeById() {
        return employeeById;
    }

    public List<Attendance> getAttendanceRecords() {
        return attendanceRecords;
    }

    public EmployeeController getEmployeeController() {
        return employeeController;
    }
}