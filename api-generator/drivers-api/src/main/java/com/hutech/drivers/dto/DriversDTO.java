package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class DriversDTO {
    private String id;
    private PersonalDetailsDTO personalDetails;
    private ContactDetailsDTO contactDetails;
    private LicenseDetailsDTO licenseDetails;
    private EmploymentDetailsDTO employmentDetails;
    private EmergencyContactDTO emergencyContact;
    private DocumentsUploadDTO documentsUpload;
    private AddressDTO address;
    private String vehicle;
    private String organization;
}
