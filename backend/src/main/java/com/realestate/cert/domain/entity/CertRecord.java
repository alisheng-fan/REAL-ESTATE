package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cert.cert_record")
public class CertRecord {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String action;
    private Long operatorId;
    private LocalDateTime operateTime;
    private String remark;
}