package com.realestate.cert.domain.dto;

import lombok.Data;

@Data
public class CertApplyQueryDTO {
    private String certType;
    private String companyName;
    private String status;
    private String applyNo;
}