package com.realestate.project.domain.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ProjPublicityVO {
    private Long id;
    private Long applyId;
    private String projName;
    private String companyName;
    private String publicityContent;
    private LocalDate publicityStart;
    private LocalDate publicityEnd;
    private String publicityStatus;
    private String publicityStatusName;
}