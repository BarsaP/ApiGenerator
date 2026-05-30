package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
public class EmploymentDetailsDTO {
    private String employeeId;
    private LocalDate joiningDate;
    private int salary;
    private LocalDateTime shiftStartTime;
    private LocalDateTime shiftEndTime;
}
