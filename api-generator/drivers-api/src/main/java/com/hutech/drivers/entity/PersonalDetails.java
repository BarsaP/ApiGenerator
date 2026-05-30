package com.hutech.drivers.entity;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PersonalDetails {
    private LocalDate dateOfBirth;
    private String gender;
    private String name;
}
