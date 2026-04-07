package com.realestate.project.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("project.proj_record")
public class ProjRecord {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String action;
    private Long operatorId;
    private LocalDateTime operateTime;
    private String remark;
}