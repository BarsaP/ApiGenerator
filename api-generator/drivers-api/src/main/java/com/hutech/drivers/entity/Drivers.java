package com.hutech.drivers.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "driverss")
@Data
public class Drivers {
    @Id
    private String id;
    private PersonalDetails personalDetails;
    private ContactDetails contactDetails;
    private LicenseDetails licenseDetails;
    private EmploymentDetails employmentDetails;
    private EmergencyContact emergencyContact;
    private DocumentsUpload documentsUpload;
    private Address address;
    private String vehicle;
    private String organization;
    private boolean deleted;
}
