package com.hutech.drivers.entity;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LicenseDetails {
    private String licenseNumber;
    private LocalDate licenseExpiryDate;
    private String licenseType;
    private String issuingAuthority;
}
