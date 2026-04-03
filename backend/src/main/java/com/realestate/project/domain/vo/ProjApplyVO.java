package com.realestate.project.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProjApplyVO {
    private Long id;
    private String applyNo;
    private String projType;
    private String projTypeName;
    private String projName;
    private String projAddress;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String status;
    private String statusName;
    private LocalDateTime applyTime;
    private LocalDateTime updateTime;
    private List<String> attachmentIds;
}