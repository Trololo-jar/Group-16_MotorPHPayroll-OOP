package com.comprog2.controller;

import java.util.List;
import java.util.Map;

import com.comprog2.filehandler.CSVHandler;
import com.comprog2.model.Employee;

public class EmployeeController {

    private final List<Employee> employees;
    private final Map<String, Employee> employeeById;
    private final String empFile;
    
    /**
    * Constructor for EmployeeController with access to employee records
    * and the employee CSV file
    */
    public EmployeeController(
            List<Employee> employees,
            Map<String, Employee> employeeById,
            String empFile) {

        this.employees = employees;
        this.employeeById = employeeById;
        this.empFile = empFile;
    }

    //Find employee by employee number
    public Employee findByEmpNo(String empNo) {
        return employeeById.get(empNo);
    }

    //Create new employee record
    public boolean createEmployee(Employee employee) {

        if (employee == null) {
            return false;
        }

        if (employeeById.containsKey(employee.getEmpNo())) {
            return false;
        }

        employees.add(employee);
        employeeById.put(employee.getEmpNo(), employee);

        return CSVHandler.saveEmployees(empFile, employees);
    }

    //Update existing employee record
    public boolean updateEmployee(Employee updatedEmployee) {

        if (updatedEmployee == null) {
            return false;
        }

        String empNo = updatedEmployee.getEmpNo();

        Employee existing = employeeById.get(empNo);

        if (existing == null) {
            return false;
        }

        int index = employees.indexOf(existing);

        if (index >= 0) {
            employees.set(index, updatedEmployee);
        }

        employeeById.put(empNo, updatedEmployee);

        return CSVHandler.saveEmployees(empFile, employees);
    }

    //Delete employee record
    public boolean deleteEmployee(String empNo) {

        Employee existing = employeeById.get(empNo);

        if (existing == null) {
            return false;
        }

        employees.remove(existing);
        employeeById.remove(empNo);

        return CSVHandler.saveEmployees(empFile, employees);
    }
}