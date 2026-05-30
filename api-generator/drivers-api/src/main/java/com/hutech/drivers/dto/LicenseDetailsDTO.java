package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class LicenseDetailsDTO {
    private String licenseNumber;
    private LocalDate licenseExpiryDate;
    private String licenseType;
    private String issuingAuthority;
}
