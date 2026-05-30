package com.hutech.drivers.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
public class EmploymentDetails {
    private String employeeId;
    private LocalDate joiningDate;
    private int salary;
    private LocalDateTime shiftStartTime;
    private LocalDateTime shiftEndTime;
}
