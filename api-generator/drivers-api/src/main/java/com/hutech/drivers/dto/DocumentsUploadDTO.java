package com.hutech.drivers.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class DocumentsUploadDTO {
    private String license;
    private String aadhar;
    private String pan;
    private String policeVerification;
}
