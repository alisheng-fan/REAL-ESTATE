package com.realestate.cert.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CertApplyVO {
    private Long id;
    private String applyNo;
    private String certType;
    private String certTypeName;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String contactEmail;
    private String status;
    private String statusName;
    private LocalDateTime applyTime;
    private LocalDateTime updateTime;
    private List<CertDetailVO> details;
    private List<CertAttachmentVO> attachments;

    @Data
    public static class CertDetailVO {
        private String itemKey;
        private String itemValue;
        private String itemType;
    }

    @Data
    public static class CertAttachmentVO {
        private Long id;
        private String fileName;
        private String filePath;
        private Long fileSize;
    }
}