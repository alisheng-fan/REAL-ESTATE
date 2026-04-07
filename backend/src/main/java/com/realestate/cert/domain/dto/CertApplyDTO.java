package com.realestate.cert.domain.dto;

import lombok.Data;
import java.util.List;

@Data
public class CertApplyDTO {
    private Long id;
    private String certType;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String contactEmail;
    private List<CertDetailDTO> details;
    private List<Long> attachmentIds;
}