package com.realestate.cert.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CertRecordVO {
    private Long id;
    private Long applyId;
    private String action;
    private String actionName;
    private Long operatorId;
    private LocalDateTime operateTime;
    private String remark;
}