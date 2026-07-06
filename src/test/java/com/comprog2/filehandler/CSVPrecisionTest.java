package com.comprog2.filehandler;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.comprog2.model.Employee;

public class CSVPrecisionTest {
    public static void main(String[] args) throws Exception {
        Path tempFile = Files.createTempFile("employees", ".csv");
        Employee employee = new Employee("1001", "Doe", "Jane", "01/01/1990", 125.4567);
        employee.setComputedGross(1250.4567);
        employee.setComputedDeductions(250.1234);
        employee.setComputedNet(1000.3333);

        boolean saved = CSVHandler.saveEmployees(tempFile.toString(), List.of(employee));
        if (!saved) {
            throw new AssertionError("Save failed");
        }

        List<Employee> loaded = CSVHandler.loadEmployees(tempFile.toString());
        Employee reloaded = loaded.get(0);

        if (Math.abs(reloaded.getHourlyRate() - employee.getHourlyRate()) > 1e-9) {
            throw new AssertionError("Hourly rate changed during save/load: " + reloaded.getHourlyRate());
        }
        if (Math.abs(reloaded.getComputedGross() - employee.getComputedGross()) > 1e-9) {
            throw new AssertionError("Computed gross changed during save/load: " + reloaded.getComputedGross());
        }
        if (Math.abs(reloaded.getComputedDeductions() - employee.getComputedDeductions()) > 1e-9) {
            throw new AssertionError("Computed deductions changed during save/load: " + reloaded.getComputedDeductions());
        }
        if (Math.abs(reloaded.getComputedNet() - employee.getComputedNet()) > 1e-9) {
            throw new AssertionError("Computed net changed during save/load: " + reloaded.getComputedNet());
        }

        System.out.println("CSV precision test passed");
    }
}
