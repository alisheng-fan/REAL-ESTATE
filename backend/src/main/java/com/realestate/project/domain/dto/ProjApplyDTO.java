package com.realestate.project.domain.dto;

import lombok.Data;

@Data
public class ProjApplyDTO {
    private Long id;
    private String projType;
    private String projName;
    private String projAddress;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String status;
}