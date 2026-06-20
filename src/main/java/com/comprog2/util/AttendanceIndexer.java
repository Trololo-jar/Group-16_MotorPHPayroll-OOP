package com.comprog2.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.comprog2.controller.PayrollController;
import static com.comprog2.main.MotorphPayrollSystem.YEAR;
import com.comprog2.model.Attendance;

/**
 * Indexes attendance records by employee number and month for fast lookup.
 */
public final class AttendanceIndexer {

    private static final double[] EMPTY_HOURS = {0.0, 0.0};
    private final Map<String, Map<Integer, double[]>> attendanceIndex = new HashMap<>();

    /**
     * Builds an index of attendance records keyed by employee number and month.
     * <p>
     * Records are filtered to only include the configured payroll year.
     * Each entry stores first-half and second-half total worked hours.
     *
     * @param records the list of attendance records to index; may be {@code null}
     */
    public AttendanceIndexer(List<Attendance> records) {
        if (records == null) {
            return;
        }

        for (Attendance record : records) {
            if (record == null) {
                continue;
            }

            String empNo = record.getEmpNo();
            int year = record.getYear();
            int month = record.getMonth();

            if (empNo == null || year != YEAR) {
                continue;
            }

            attendanceIndex
                    .computeIfAbsent(empNo, key -> new HashMap<>())
                    .computeIfAbsent(month, key -> new double[]{0.0, 0.0});

            double[] monthlyHours = attendanceIndex.get(empNo).get(month);
            double hours = PayrollController.computeHours(record.getLogin(), record.getLogout());
            if (record.getDay() <= 15) {
                monthlyHours[0] += hours;
            } else {
                monthlyHours[1] += hours;
            }
        }
    }

    /**
     * Retrieves the stored total worked hours for an employee in a specific month.
     *
     * @param empNo the employee number to look up
     * @param month the month number (1-12) to retrieve hours for
     * @return an array with first-half hours at index 0 and second-half hours at index 1,
     *         or an empty hours array when no data is available
     */
    public double[] getMonthlyHours(String empNo, int month) {
        if (empNo == null) {
            return EMPTY_HOURS;
        }

        Map<Integer, double[]> empMonths = attendanceIndex.get(empNo);
        if (empMonths == null) {
            return EMPTY_HOURS;
        }

        return empMonths.getOrDefault(month, EMPTY_HOURS);
    }

    /**
     * Determines whether attendance records exist for the specified employee.
     *
     * @param empNo the employee number to verify
     * @return {@code true} if there is at least one indexed record for the employee,
     *         {@code false} otherwise
     */
    public boolean hasEmployeeRecord(String empNo) {
        return empNo != null && attendanceIndex.containsKey(empNo);
    }
}
