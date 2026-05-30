package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class ContactDetailsDTO {
    @NotNull(message = "mobileNumber is mandatory")
    private String mobileNumber;
    private String email;
}
