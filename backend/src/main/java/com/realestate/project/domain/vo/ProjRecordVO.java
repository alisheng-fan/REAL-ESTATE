package com.realestate.project.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProjRecordVO {
    private Long id;
    private Long applyId;
    private String action;
    private String actionName;
    private Long operatorId;
    private LocalDateTime operateTime;
    private String remark;
}