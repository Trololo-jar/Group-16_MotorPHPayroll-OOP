package com.comprog2.model;

/**
 *This is the employee model class
 * 
 */
public class Employee {

    //Create variable here for employee information based on csv file\
    //Add variables based on csv employee if needed to show in gui
    private String empNo;
    private String lastName;
    private String firstName;
    private String birthday;
    private double hourlyRate;
    
    //Create constuctor for  the variables above
    //Constructor
    
    public Employee(String empNo,
                    String lastName,
                    String firstName,
                    String birthday,
                    double hourlyRate){
    // Reference the variables
        this.empNo = empNo;
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthday = birthday;
        this.hourlyRate = hourlyRate;
    }
    
    //Create the getters
    public String getEmpNo(){
        return empNo;
    }
    
    public String getLastName(){
        return lastName;
    }
    
    public String getFirstName(){
        return firstName;
    }
    
    public String getBirthday(){
        return birthday;
    }
    
    public double getHourlyRate(){
        return hourlyRate;
    }    
}
