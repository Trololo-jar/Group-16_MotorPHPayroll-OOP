package com.comprog2.model;

/**
 * Employee model class for payroll and salary persistence.
 */
public class Employee {

    private String empNo;
    private String lastName;
    private String firstName;
    private String birthday;
    private String address;
    private String phoneNumber;
    private String sssNo;
    private String philhealthNo;
    private String tinNo;
    private String pagibigNo;
    private String status;
    private String position;
    private String immediateSupervisor;
    private String basicSalary;
    private String riceSubsidy;
    private String phoneAllowance;
    private String clothingAllowance;
    private String grossSemiMonthlyRate;
    private double hourlyRate;
    private double computedGross;
    private double computedDeductions;
    private double computedNet;

    public Employee(String empNo,
                    String lastName,
                    String firstName,
                    String birthday,
                    double hourlyRate) {
        this(empNo, lastName, firstName, birthday,
                "", "", "", "", "", "", "", "", "", "", "", "", "", "",
                hourlyRate, 0, 0, 0);
    }

    public Employee(String empNo,
                    String lastName,
                    String firstName,
                    String birthday,
                    String address,
                    String phoneNumber,
                    String sssNo,
                    String philhealthNo,
                    String tinNo,
                    String pagibigNo,
                    String status,
                    String position,
                    String immediateSupervisor,
                    String basicSalary,
                    String riceSubsidy,
                    String phoneAllowance,
                    String clothingAllowance,
                    String grossSemiMonthlyRate,
                    double hourlyRate,
                    double computedGross,
                    double computedDeductions,
                    double computedNet) {
        this.empNo = empNo;
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthday = birthday;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.sssNo = sssNo;
        this.philhealthNo = philhealthNo;
        this.tinNo = tinNo;
        this.pagibigNo = pagibigNo;
        this.status = status;
        this.position = position;
        this.immediateSupervisor = immediateSupervisor;
        this.basicSalary = basicSalary;
        this.riceSubsidy = riceSubsidy;
        this.phoneAllowance = phoneAllowance;
        this.clothingAllowance = clothingAllowance;
        this.grossSemiMonthlyRate = grossSemiMonthlyRate;
        this.hourlyRate = hourlyRate;
        this.computedGross = computedGross;
        this.computedDeductions = computedDeductions;
        this.computedNet = computedNet;
    }

    public String getEmpNo() {
        return empNo;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getBirthday() {
        return birthday;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getSssNo() {
        return sssNo;
    }

    public String getPhilhealthNo() {
        return philhealthNo;
    }

    public String getTinNo() {
        return tinNo;
    }

    public String getPagibigNo() {
        return pagibigNo;
    }

    public String getStatus() {
        return status;
    }

    public String getPosition() {
        return position;
    }

    public String getImmediateSupervisor() {
        return immediateSupervisor;
    }

    public String getBasicSalary() {
        return basicSalary;
    }

    public String getRiceSubsidy() {
        return riceSubsidy;
    }

    public String getPhoneAllowance() {
        return phoneAllowance;
    }

    public String getClothingAllowance() {
        return clothingAllowance;
    }

    public String getGrossSemiMonthlyRate() {
        return grossSemiMonthlyRate;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public double getComputedGross() {
        return computedGross;
    }

    public void setComputedGross(double computedGross) {
        this.computedGross = computedGross;
    }

    public double getComputedDeductions() {
        return computedDeductions;
    }

    public void setComputedDeductions(double computedDeductions) {
        this.computedDeductions = computedDeductions;
    }

    public double getComputedNet() {
        return computedNet;
    }

    public void setComputedNet(double computedNet) {
        this.computedNet = computedNet;
    }
}
