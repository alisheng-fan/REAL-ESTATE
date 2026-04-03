package com.realestate.project.domain.dto;

import lombok.Data;

@Data
public class ProjApplyQueryDTO {
    private String projType;
    private String projName;
    private String companyName;
    private String status;
}