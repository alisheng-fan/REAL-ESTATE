package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cert.cert_apply")
public class CertApply extends BaseEntity {
    private String applyNo;
    private String certType;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String contactEmail;
    private String status;
    private Long applyUserId;
    private LocalDateTime applyTime;
}