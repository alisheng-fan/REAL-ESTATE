package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cert.cert_apply_detail")
public class CertApplyDetail {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String itemKey;
    private String itemValue;
    private String itemType;
    private LocalDateTime createTime;
}