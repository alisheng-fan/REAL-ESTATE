package com.realestate.project.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("project.proj_apply")
public class ProjApply extends BaseEntity {
    private String applyNo;
    private String projType;
    private String projName;
    private String projAddress;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String status;
    private Long applyUserId;
    private LocalDateTime applyTime;
}