package com.realestate.project.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("project.proj_publicity")
public class ProjPublicity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String publicityContent;
    private LocalDate publicityStart;
    private LocalDate publicityEnd;
    private String publicityStatus;
    private LocalDateTime createTime;
}