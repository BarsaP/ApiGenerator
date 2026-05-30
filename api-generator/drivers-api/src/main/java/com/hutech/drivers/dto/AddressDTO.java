package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class AddressDTO {
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String pincode;
}
