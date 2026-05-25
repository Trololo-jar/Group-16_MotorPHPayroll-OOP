package com.comprog2.service;

import com.comprog2.model.Employee;
import java.util.List;

// Handles employee-related lookups.
public class EmployeeService {

    private final List<Employee> employees;

    // Receives employee list once, then reuses it for searches.
    public EmployeeService(List<Employee> employees) {
        this.employees = employees;
    }

    // Finds one employee by employee number.
    public Employee findByEmpNo(String empNo) {
        for (Employee employee : employees) {
            if (employee.getEmpNo().equals(empNo)) {
                return employee;
            }
        }
        return null;
    }
}
