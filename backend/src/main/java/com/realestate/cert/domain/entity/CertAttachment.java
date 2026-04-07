package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cert.cert_attachment")
public class CertAttachment {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Long uploadUserId;
    private LocalDateTime uploadTime;
}