package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class EmergencyContactDTO {
    private String name;
    private String relation;
    private String phoneNumber;
}
