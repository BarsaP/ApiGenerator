package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class PersonalDetailsDTO {
    private LocalDate dateOfBirth;
    private String gender;
    @NotNull(message = "name is mandatory")
    private String name;
}
