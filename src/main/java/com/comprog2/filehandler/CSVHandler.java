package com.comprog2.filehandler;

import com.comprog2.model.Attendance;
import com.comprog2.model.Employee;

// BufferedReader allows rading text files line by line
import java.io.BufferedReader;
// FileReader allows opening and reading files from the file system or computer
import java.io.FileReader;
// LocalTime represents aaa specific time without date -- to be used for logging in and logging out like 8:30
import java.time.LocalTime;
// DateTimeFormatter allows parsing time strings like "15:00" into LocalTime objects or in simpler terms, it converts text like "15:00" into a usable time object
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Let's separate the readers
 * This class will handle all the parsing of csv files
 */
public class CSVHandler {

    private static final int COL_EMP_NO = 0;
    private static final int COL_DATE = 3;
    private static final int COL_LOGIN = 4;
    private static final int COL_LOGOUT = 5;
    
   // FIND ALL CSV parser methods in the MotorphPayrollSystem.java
   //Create method for parsing here
    public static List<Employee> loadEmployees(String EMP_FILE) {
        List<Employee> employees = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(EMP_FILE))) {
            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // split csv safely (handles commas inside quotes)
                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                // we need to remove this since we have separated and specificly declared the data we want to use                
                //employees.add(data); 
                //Declare the data we want to fetch
                //create object here for Employee
                // and store it in data String Array
                //Determine which column 
                Employee emp = new Employee(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        //the last one should be declared as double since the original variable is double
                        //use utility method to parse double as a string since we will need to display this in the GUI
                        Double.parseDouble(data[18])
                );
                //then add it in theobject emp you declared above
                employees.add(emp);
                
            }
        } catch (Exception e) {
            System.out.println("Error reading employee file.");
            e.printStackTrace();
        }
        
        return employees;
    }
    
    
    // We still need to get the loader for Attendance here since it uses the parsing method
    //ATTTENDANCE DATA - OBJECTS
    // loads attendance csv file into Attendance objects
    public static List<Attendance> loadAttendance(String ATT_FILE) {
        List<Attendance> records = new ArrayList<>();
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");

        try (BufferedReader br = new BufferedReader(new FileReader(ATT_FILE))) {
            br.readLine(); // skip header
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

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
