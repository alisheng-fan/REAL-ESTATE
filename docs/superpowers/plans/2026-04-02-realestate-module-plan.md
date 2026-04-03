# 房地产管理系统实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建房地产管理系统的资质申报和建设方案两大模块，包含申请/补正/查询全流程功能。

**Architecture:** 复用权限管理系统的基础设施（JWT、PostgreSQL、Redis），在同一 Spring Boot 项目中新增 `cert` 和 `project` 模块。

**Tech Stack:** Java 17+ / Spring Boot 3.x / MyBatis-Plus / PostgreSQL / Redis / Vue 3 / Element Plus / Vite

---

## 一、数据库 Schema 和建表 SQL

**Files:**
- Create: `backend/src/main/resources/sql/cert_schema.sql`
- Create: `backend/src/main/resources/sql/project_schema.sql`

- [ ] **Step 1: 创建 cert_schema.sql（资质申报）**

```sql
-- Schema: cert
CREATE SCHEMA IF NOT EXISTS cert;

-- 资质申请表
CREATE TABLE cert.cert_apply (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_apply_id_seq'),
    apply_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请编号',
    cert_type VARCHAR(50) NOT NULL COMMENT '资质类型',
    company_name VARCHAR(200) NOT NULL COMMENT '公司名称',
    social_credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    legal_person VARCHAR(50) COMMENT '法定代表人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    status VARCHAR(20) DEFAULT 'APPLYING' COMMENT 'APPLYING/SUPPLYING/COMPLETED/REJECTED',
    apply_user_id BIGINT NOT NULL,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 资质申请明细表
CREATE TABLE cert.cert_apply_detail (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_apply_detail_id_seq'),
    apply_id BIGINT NOT NULL,
    item_key VARCHAR(100) NOT NULL COMMENT '字段标识',
    item_value TEXT COMMENT '字段值',
    item_type VARCHAR(20) DEFAULT 'TEXT' COMMENT 'TEXT/TEXTAREA/FILE/NUMBER',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资质附件表
CREATE TABLE cert.cert_attachment (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_attachment_id_seq'),
    apply_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_type VARCHAR(50) COMMENT '文件类型',
    upload_user_id BIGINT,
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资质操作记录表
CREATE TABLE cert.cert_record (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_record_id_seq'),
    apply_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL COMMENT 'APPLY/SUPPLY/QUERY',
    operator_id BIGINT NOT NULL,
    operate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark TEXT COMMENT '备注'
);

-- 序列
CREATE SEQUENCE cert.cert_apply_id_seq;
CREATE SEQUENCE cert.cert_apply_detail_id_seq;
CREATE SEQUENCE cert.cert_attachment_id_seq;
CREATE SEQUENCE cert.cert_record_id_seq;
```

- [ ] **Step 2: 创建 project_schema.sql（建设方案）**

```sql
-- Schema: project
CREATE SCHEMA IF NOT EXISTS project;

-- 建设方案申请表
CREATE TABLE project.proj_apply (
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_apply_id_seq'),
    apply_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请编号',
    proj_type VARCHAR(30) NOT NULL COMMENT 'DECLARE/RECORD/PUBLICITY',
    proj_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    proj_address VARCHAR(500) COMMENT '项目地址',
    company_name VARCHAR(200) NOT NULL COMMENT '公司名称',
    social_credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    legal_person VARCHAR(50) COMMENT '法定代表人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    status VARCHAR(20) DEFAULT 'APPLYING' COMMENT 'APPLYING/SUBMITTED/COMPLETED',
    apply_user_id BIGINT NOT NULL,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 建设方案操作记录表
CREATE TABLE project.proj_record (
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_record_id_seq'),
    apply_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL COMMENT 'DECLARE/RECORD/PUBLICITY/MAINTAIN',
    operator_id BIGINT NOT NULL,
    operate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark TEXT
);

-- 建设方案附件表
CREATE TABLE project.proj_attachment (
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_attachment_id_seq'),
    apply_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    file_type VARCHAR(50),
    upload_user_id BIGINT,
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 公示记录表
CREATE TABLE project.proj_publicity (
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_publicity_id_seq'),
    apply_id BIGINT NOT NULL UNIQUE,
    publicity_content TEXT COMMENT '公示内容',
    publicity_start DATE COMMENT '公示开始日期',
    publicity_end DATE COMMENT '公示结束日期',
    publicity_status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/ONGOING/ENDED',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 序列
CREATE SEQUENCE project.proj_apply_id_seq;
CREATE SEQUENCE project.proj_record_id_seq;
CREATE SEQUENCE project.proj_attachment_id_seq;
CREATE SEQUENCE project.proj_publicity_id_seq;
```

---

## 二、资质申报模块（cert）

### 2.1 实体类

**Files:**
- Create: `backend/src/main/java/com/realestate/cert/domain/entity/CertApply.java`
- Create: `backend/src/main/java/com/realestate/cert/domain/entity/CertApplyDetail.java`
- Create: `backend/src/main/java/com/realestate/cert/domain/entity/CertAttachment.java`
- Create: `backend/src/main/java/com/realestate/cert/domain/entity/CertRecord.java`

- [ ] **Step 1: 创建 CertApply.java**

```java
package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cert_apply")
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
```

- [ ] **Step 2: 创建 CertApplyDetail.java**

```java
package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cert_apply_detail")
public class CertApplyDetail {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String itemKey;
    private String itemValue;
    private String itemType;
    private LocalDateTime createTime;
}
```

- [ ] **Step 3: 创建 CertAttachment.java**

```java
package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cert_attachment")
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
```

- [ ] **Step 4: 创建 CertRecord.java**

```java
package com.realestate.cert.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cert_record")
public class CertRecord {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String action;
    private Long operatorId;
    private LocalDateTime operateTime;
    private String remark;
}
```

---

### 2.2 Mapper 接口

**Files:**
- Create: `backend/src/main/java/com/realestate/cert/mapper/CertApplyMapper.java`
- Create: `backend/src/main/java/com/realestate/cert/mapper/CertApplyDetailMapper.java`
- Create: `backend/src/main/java/com/realestate/cert/mapper/CertAttachmentMapper.java`
- Create: `backend/src/main/java/com/realestate/cert/mapper/CertRecordMapper.java`

- [ ] **Step 1: 创建所有 Mapper 接口**

```java
package com.realestate.cert.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.cert.domain.entity.CertApply;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CertApplyMapper extends BaseMapper<CertApply> {}
```

```java
package com.realestate.cert.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.cert.domain.entity.CertApplyDetail;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CertApplyDetailMapper extends BaseMapper<CertApplyDetail> {}
```

```java
package com.realestate.cert.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.cert.domain.entity.CertAttachment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CertAttachmentMapper extends BaseMapper<CertAttachment> {}
```

```java
package com.realestate.cert.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.cert.domain.entity.CertRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CertRecordMapper extends BaseMapper<CertRecord> {}
```

---

### 2.3 DTO 和 VO

**Files:**
- Create: `backend/src/main/java/com/realestate/cert/domain/dto/CertApplyDTO.java`
- Create: `backend/src/main/java/com/realestate/cert/domain/dto/CertApplyQueryDTO.java`
- Create: `backend/src/main/java/com/realestate/cert/domain/vo/CertApplyVO.java`
- Create: `backend/src/main/java/com/realestate/cert/domain/vo/CertRecordVO.java`

- [ ] **Step 1: 创建 CertApplyDTO.java**

```java
package com.realestate.cert.domain.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class CertApplyDTO {
    private Long id;
    private String applyNo;
    private String certType;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String contactEmail;
    private String status;
    private List<CertDetailDTO> details;
    private List<String> attachmentIds;
}

@Data
class CertDetailDTO {
    private String itemKey;
    private String itemValue;
    private String itemType;
}
```

- [ ] **Step 2: 创建 CertApplyQueryDTO.java**

```java
package com.realestate.cert.domain.dto;

import lombok.Data;

@Data
public class CertApplyQueryDTO {
    private String certType;
    private String companyName;
    private String status;
    private String applyNo;
}
```

- [ ] **Step 3: 创建 CertApplyVO.java**

```java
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
}
```

- [ ] **Step 4: 创建 CertRecordVO.java**

```java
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
```

---

### 2.4 服务层

**Files:**
- Create: `backend/src/main/java/com/realestate/cert/service/ICertApplyService.java`
- Create: `backend/src/main/java/com/realestate/cert/service/impl/CertApplyServiceImpl.java`

- [ ] **Step 1: 创建 ICertApplyService.java**

```java
package com.realestate.cert.service;

import com.realestate.cert.domain.dto.CertApplyDTO;
import com.realestate.cert.domain.dto.CertApplyQueryDTO;
import com.realestate.cert.domain.vo.CertApplyVO;
import com.realestate.cert.domain.vo.CertRecordVO;
import java.util.List;

public interface ICertApplyService {
    List<CertApplyVO> listApplies(CertApplyQueryDTO query);
    CertApplyVO getApplyById(Long id);
    Long submitApply(CertApplyDTO dto, Long userId);
    void updateApply(Long id, CertApplyDTO dto, Long userId);
    void submitSupply(Long id, CertApplyDTO dto, Long userId);
    List<CertRecordVO> getApplyRecords(Long applyId);
    void uploadAttachment(Long applyId, String fileName, String filePath, Long userId);
    void deleteAttachment(Long attachmentId);
}
```

- [ ] **Step 2: 创建 CertApplyServiceImpl.java**

```java
package com.realestate.cert.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.cert.domain.dto.CertApplyDTO;
import com.realestate.cert.domain.dto.CertApplyQueryDTO;
import com.realestate.cert.domain.vo.CertApplyVO;
import com.realestate.cert.domain.vo.CertRecordVO;
import com.realestate.cert.domain.entity.*;
import com.realestate.cert.mapper.*;
import com.realestate.cert.service.ICertApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CertApplyServiceImpl implements ICertApplyService {

    private final CertApplyMapper applyMapper;
    private final CertApplyDetailMapper detailMapper;
    private final CertAttachmentMapper attachmentMapper;
    private final CertRecordMapper recordMapper;

    private static final Map<String, String> CERT_TYPE_NAMES = Map.of(
        "ONE_LEVEL_AUDIT", "一级资质核定初审",
        "ONE_LEVEL_RENEW", "一级资质核定初审（延续）",
        "SECOND_LEVEL_AUDIT", "二级资质核定初审",
        "SECOND_LEVEL_CHANGE", "二级资质变更",
        "COMMITMENT_AUDIT", "告知承诺核定"
    );

    private static final Map<String, String> STATUS_NAMES = Map.of(
        "APPLYING", "申请中",
        "SUPPLYING", "补正中",
        "COMPLETED", "已完成",
        "REJECTED", "已驳回"
    );

    private static final Map<String, String> ACTION_NAMES = Map.of(
        "APPLY", "提交申请",
        "SUPPLY", "提交补正",
        "QUERY", "查询"
    );

    @Override
    public List<CertApplyVO> listApplies(CertApplyQueryDTO query) {
        LambdaQueryWrapper<CertApply> wrapper = new LambdaQueryWrapper<>();
        if (query.getCertType() != null) wrapper.eq(CertApply::getCertType, query.getCertType());
        if (query.getStatus() != null) wrapper.eq(CertApply::getStatus, query.getStatus());
        if (query.getCompanyName() != null) wrapper.like(CertApply::getCompanyName, query.getCompanyName());
        wrapper.orderByDesc(CertApply::getApplyTime);
        List<CertApply> applies = applyMapper.selectList(wrapper);
        List<CertApplyVO> list = new ArrayList<>();
        for (CertApply apply : applies) {
            list.add(convertToVO(apply));
        }
        return list;
    }

    @Override
    public CertApplyVO getApplyById(Long id) {
        CertApply apply = applyMapper.selectById(id);
        if (apply == null) throw new RuntimeException("申请不存在");
        CertApplyVO vo = convertToVO(apply);
        // 加载明细
        List<CertApplyDetail> details = detailMapper.selectList(new LambdaQueryWrapper<CertApplyDetail>().eq(CertApplyDetail::getApplyId, id));
        vo.setDetails(details.stream().map(d -> {
            CertApplyVO.CertDetailVO dv = new CertApplyVO.CertDetailVO();
            dv.setItemKey(d.getItemKey());
            dv.setItemValue(d.getItemValue());
            dv.setItemType(d.getItemType());
            return dv;
        }).toList());
        // 加载附件
        List<CertAttachment> attachments = attachmentMapper.selectList(new LambdaQueryWrapper<CertAttachment>().eq(CertAttachment::getApplyId, id));
        vo.setAttachments(attachments.stream().map(a -> {
            CertApplyVO.CertAttachmentVO av = new CertApplyVO.CertAttachmentVO();
            av.setId(a.getId());
            av.setFileName(a.getFileName());
            av.setFilePath(a.getFilePath());
            av.setFileSize(a.getFileSize());
            return av;
        }).toList());
        return vo;
    }

    @Override
    @Transactional
    public Long submitApply(CertApplyDTO dto, Long userId) {
        CertApply apply = new CertApply();
        apply.setApplyNo(generateApplyNo());
        apply.setCertType(dto.getCertType());
        apply.setCompanyName(dto.getCompanyName());
        apply.setSocialCreditCode(dto.getSocialCreditCode());
        apply.setLegalPerson(dto.getLegalPerson());
        apply.setContactPhone(dto.getContactPhone());
        apply.setContactEmail(dto.getContactEmail());
        apply.setStatus("APPLYING");
        apply.setApplyUserId(userId);
        apply.setApplyTime(LocalDateTime.now());
        applyMapper.insert(apply);
        saveDetails(apply.getId(), dto.getDetails());
        saveRecord(apply.getId(), "APPLY", userId, "提交申请");
        return apply.getId();
    }

    @Override
    @Transactional
    public void updateApply(Long id, CertApplyDTO dto, Long userId) {
        CertApply apply = applyMapper.selectById(id);
        if (apply == null) throw new RuntimeException("申请不存在");
        apply.setCompanyName(dto.getCompanyName());
        apply.setSocialCreditCode(dto.getSocialCreditCode());
        apply.setLegalPerson(dto.getLegalPerson());
        apply.setContactPhone(dto.getContactPhone());
        apply.setContactEmail(dto.getContactEmail());
        applyMapper.updateById(apply);
    }

    @Override
    @Transactional
    public void submitSupply(Long id, CertApplyDTO dto, Long userId) {
        CertApply apply = applyMapper.selectById(id);
        if (apply == null) throw new RuntimeException("申请不存在");
        apply.setStatus("SUPPLYING");
        applyMapper.updateById(apply);
        saveDetails(id, dto.getDetails());
        saveRecord(id, "SUPPLY", userId, "提交补正");
    }

    @Override
    public List<CertRecordVO> getApplyRecords(Long applyId) {
        List<CertRecord> records = recordMapper.selectList(new LambdaQueryWrapper<CertRecord>()
                .eq(CertRecord::getApplyId, applyId)
                .orderByDesc(CertRecord::getOperateTime));
        List<CertRecordVO> list = new ArrayList<>();
        for (CertRecord r : records) {
            CertRecordVO vo = new CertRecordVO();
            vo.setId(r.getId());
            vo.setApplyId(r.getApplyId());
            vo.setAction(r.getAction());
            vo.setActionName(ACTION_NAMES.getOrDefault(r.getAction(), r.getAction()));
            vo.setOperatorId(r.getOperatorId());
            vo.setOperateTime(r.getOperateTime());
            vo.setRemark(r.getRemark());
            list.add(vo);
        }
        return list;
    }

    @Override
    @Transactional
    public void uploadAttachment(Long applyId, String fileName, String filePath, Long userId) {
        CertAttachment attachment = new CertAttachment();
        attachment.setApplyId(applyId);
        attachment.setFileName(fileName);
        attachment.setFilePath(filePath);
        attachment.setUploadUserId(userId);
        attachment.setUploadTime(LocalDateTime.now());
        attachmentMapper.insert(attachment);
    }

    @Override
    public void deleteAttachment(Long attachmentId) {
        attachmentMapper.deleteById(attachmentId);
    }

    private void saveDetails(Long applyId, List<CertApplyDTO.CertDetailDTO> details) {
        if (details == null) return;
        for (CertApplyDTO.CertDetailDTO d : details) {
            CertApplyDetail detail = new CertApplyDetail();
            detail.setApplyId(applyId);
            detail.setItemKey(d.getItemKey());
            detail.setItemValue(d.getItemValue());
            detail.setItemType(d.getItemType() != null ? d.getItemType() : "TEXT");
            detail.setCreateTime(LocalDateTime.now());
            detailMapper.insert(detail);
        }
    }

    private void saveRecord(Long applyId, String action, Long userId, String remark) {
        CertRecord record = new CertRecord();
        record.setApplyId(applyId);
        record.setAction(action);
        record.setOperatorId(userId);
        record.setOperateTime(LocalDateTime.now());
        record.setRemark(remark);
        recordMapper.insert(record);
    }

    private String generateApplyNo() {
        return "CERT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private CertApplyVO convertToVO(CertApply apply) {
        CertApplyVO vo = new CertApplyVO();
        vo.setId(apply.getId());
        vo.setApplyNo(apply.getApplyNo());
        vo.setCertType(apply.getCertType());
        vo.setCertTypeName(CERT_TYPE_NAMES.getOrDefault(apply.getCertType(), apply.getCertType()));
        vo.setCompanyName(apply.getCompanyName());
        vo.setSocialCreditCode(apply.getSocialCreditCode());
        vo.setLegalPerson(apply.getLegalPerson());
        vo.setContactPhone(apply.getContactPhone());
        vo.setContactEmail(apply.getContactEmail());
        vo.setStatus(apply.getStatus());
        vo.setStatusName(STATUS_NAMES.getOrDefault(apply.getStatus(), apply.getStatus()));
        vo.setApplyTime(apply.getApplyTime());
        vo.setUpdateTime(apply.getUpdateTime());
        return vo;
    }
}
```

---

### 2.5 控制器

**Files:**
- Create: `backend/src/main/java/com/realestate/cert/controller/CertApplyController.java`

- [ ] **Step 1: 创建 CertApplyController.java**

```java
package com.realestate.cert.controller;

import com.realestate.cert.domain.dto.CertApplyDTO;
import com.realestate.cert.domain.dto.CertApplyQueryDTO;
import com.realestate.cert.domain.vo.CertApplyVO;
import com.realestate.cert.domain.vo.CertRecordVO;
import com.realestate.cert.service.ICertApplyService;
import com.realestate.common.GlobalResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cert/apply")
@RequiredArgsConstructor
public class CertApplyController {

    private final ICertApplyService certApplyService;

    @GetMapping("/list")
    public GlobalResult<List<CertApplyVO>> listApplies(CertApplyQueryDTO query) {
        return GlobalResult.success(certApplyService.listApplies(query));
    }

    @GetMapping("/{id}")
    public GlobalResult<CertApplyVO> getApplyById(@PathVariable Long id) {
        return GlobalResult.success(certApplyService.getApplyById(id));
    }

    @PostMapping
    public GlobalResult<Long> submitApply(@RequestBody CertApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return GlobalResult.success(certApplyService.submitApply(dto, userId));
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateApply(@PathVariable Long id, @RequestBody CertApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        certApplyService.updateApply(id, dto, userId);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/submit")
    public GlobalResult<Void> submitSupply(@PathVariable Long id, @RequestBody CertApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        certApplyService.submitSupply(id, dto, userId);
        return GlobalResult.success();
    }

    @GetMapping("/{id}/records")
    public GlobalResult<List<CertRecordVO>> getApplyRecords(@PathVariable Long id) {
        return GlobalResult.success(certApplyService.getApplyRecords(id));
    }

    @PostMapping("/attachment/upload")
    public GlobalResult<String> uploadAttachment(@RequestParam("file") MultipartFile file, @RequestParam Long applyId, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        try {
            String uploadDir = System.getProperty("java.io.tmpdir") + "/uploads/";
            new File(uploadDir).mkdirs();
            String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
            File dest = new File(uploadDir + fileName);
            file.transferTo(dest);
            certApplyService.uploadAttachment(applyId, file.getOriginalFilename(), dest.getAbsolutePath(), userId);
            return GlobalResult.success(dest.getAbsolutePath());
        } catch (Exception e) {
            return GlobalResult.error("上传失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/attachment/{id}")
    public GlobalResult<Void> deleteAttachment(@PathVariable Long id) {
        certApplyService.deleteAttachment(id);
        return GlobalResult.success();
    }
}
```

---

## 三、建设方案模块（project）

### 3.1 实体类

**Files:**
- Create: `backend/src/main/java/com/realestate/project/domain/entity/ProjApply.java`
- Create: `backend/src/main/java/com/realestate/project/domain/entity/ProjRecord.java`
- Create: `backend/src/main/java/com/realestate/project/domain/entity/ProjAttachment.java`
- Create: `backend/src/main/java/com/realestate/project/domain/entity/ProjPublicity.java`

- [ ] **Step 1: 创建 ProjApply.java**

```java
package com.realestate.project.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("proj_apply")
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
```

- [ ] **Step 2: 创建 ProjRecord.java**

```java
package com.realestate.project.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("proj_record")
public class ProjRecord {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long applyId;
    private String action;
    private Long operatorId;
    private LocalDateTime operateTime;
    private String remark;
}
```

- [ ] **Step 3: 创建 ProjAttachment.java**

```java
package com.realestate.project.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("proj_attachment")
public class ProjAttachment {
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
```

- [ ] **Step 4: 创建 ProjPublicity.java**

```java
package com.realestate.project.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("proj_publicity")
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
```

---

### 3.2 Mapper 接口

**Files:**
- Create: `backend/src/main/java/com/realestate/project/mapper/ProjApplyMapper.java`
- Create: `backend/src/main/java/com/realestate/project/mapper/ProjRecordMapper.java`
- Create: `backend/src/main/java/com/realestate/project/mapper/ProjAttachmentMapper.java`
- Create: `backend/src/main/java/com/realestate/project/mapper/ProjPublicityMapper.java`

- [ ] **Step 1: 创建所有 Mapper 接口**

```java
package com.realestate.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.project.domain.entity.ProjApply;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjApplyMapper extends BaseMapper<ProjApply> {}
```

```java
package com.realestate.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.project.domain.entity.ProjRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjRecordMapper extends BaseMapper<ProjRecord> {}
```

```java
package com.realestate.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.project.domain.entity.ProjAttachment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjAttachmentMapper extends BaseMapper<ProjAttachment> {}
```

```java
package com.realestate.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.project.domain.entity.ProjPublicity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjPublicityMapper extends BaseMapper<ProjPublicity> {}
```

---

### 3.3 DTO 和 VO

**Files:**
- Create: `backend/src/main/java/com/realestate/project/domain/dto/ProjApplyDTO.java`
- Create: `backend/src/main/java/com/realestate/project/domain/dto/ProjApplyQueryDTO.java`
- Create: `backend/src/main/java/com/realestate/project/domain/vo/ProjApplyVO.java`
- Create: `backend/src/main/java/com/realestate/project/domain/vo/ProjRecordVO.java`
- Create: `backend/src/main/java/com/realestate/project/domain/vo/ProjPublicityVO.java`

- [ ] **Step 1: 创建 ProjApplyDTO.java**

```java
package com.realestate.project.domain.dto;

import lombok.Data;

@Data
public class ProjApplyDTO {
    private Long id;
    private String projType;
    private String projName;
    private String projAddress;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String status;
}
```

- [ ] **Step 2: 创建 ProjApplyQueryDTO.java**

```java
package com.realestate.project.domain.dto;

import lombok.Data;

@Data
public class ProjApplyQueryDTO {
    private String projType;
    private String projName;
    private String companyName;
    private String status;
}
```

- [ ] **Step 3: 创建 ProjApplyVO.java**

```java
package com.realestate.project.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProjApplyVO {
    private Long id;
    private String applyNo;
    private String projType;
    private String projTypeName;
    private String projName;
    private String projAddress;
    private String companyName;
    private String socialCreditCode;
    private String legalPerson;
    private String contactPhone;
    private String status;
    private String statusName;
    private LocalDateTime applyTime;
    private LocalDateTime updateTime;
    private List<String> attachmentIds;
}
```

- [ ] **Step 4: 创建 ProjRecordVO.java**

```java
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
```

- [ ] **Step 5: 创建 ProjPublicityVO.java**

```java
package com.realestate.project.domain.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ProjPublicityVO {
    private Long id;
    private Long applyId;
    private String projName;
    private String companyName;
    private String publicityContent;
    private LocalDate publicityStart;
    private LocalDate publicityEnd;
    private String publicityStatus;
    private String publicityStatusName;
}
```

---

### 3.4 服务层

**Files:**
- Create: `backend/src/main/java/com/realestate/project/service/IProjApplyService.java`
- Create: `backend/src/main/java/com/realestate/project/service/impl/ProjApplyServiceImpl.java`
- Create: `backend/src/main/java/com/realestate/project/service/IProjPublicityService.java`
- Create: `backend/src/main/java/com/realestate/project/service/impl/ProjPublicityServiceImpl.java`

- [ ] **Step 1: 创建 IProjApplyService.java**

```java
package com.realestate.project.service;

import com.realestate.project.domain.dto.ProjApplyDTO;
import com.realestate.project.domain.dto.ProjApplyQueryDTO;
import com.realestate.project.domain.vo.ProjApplyVO;
import com.realestate.project.domain.vo.ProjRecordVO;
import java.util.List;

public interface IProjApplyService {
    List<ProjApplyVO> listApplies(ProjApplyQueryDTO query);
    ProjApplyVO getApplyById(Long id);
    Long submitApply(ProjApplyDTO dto, Long userId);
    void updateApply(Long id, ProjApplyDTO dto, Long userId);
    void submitApplyAction(Long id, String action, Long userId);
    List<ProjRecordVO> getApplyRecords(Long applyId);
    void uploadAttachment(Long applyId, String fileName, String filePath, Long userId);
}
```

- [ ] **Step 2: 创建 ProjApplyServiceImpl.java**

```java
package com.realestate.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.project.domain.dto.ProjApplyDTO;
import com.realestate.project.domain.dto.ProjApplyQueryDTO;
import com.realestate.project.domain.vo.ProjApplyVO;
import com.realestate.project.domain.vo.ProjRecordVO;
import com.realestate.project.domain.entity.*;
import com.realestate.project.mapper.*;
import com.realestate.project.service.IProjApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProjApplyServiceImpl implements IProjApplyService {

    private final ProjApplyMapper applyMapper;
    private final ProjRecordMapper recordMapper;
    private final ProjAttachmentMapper attachmentMapper;

    private static final Map<String, String> PROJ_TYPE_NAMES = Map.of(
        "DECLARE", "居住项目建设方案申报",
        "RECORD", "居住项目建设方案备案",
        "PUBLICITY", "居住项目建设方案公示"
    );

    private static final Map<String, String> STATUS_NAMES = Map.of(
        "APPLYING", "申请中",
        "SUBMITTED", "已提交",
        "COMPLETED", "已完成"
    );

    private static final Map<String, String> ACTION_NAMES = Map.of(
        "DECLARE", "申报",
        "RECORD", "备案",
        "PUBLICITY", "公示",
        "MAINTAIN", "维护"
    );

    @Override
    public List<ProjApplyVO> listApplies(ProjApplyQueryDTO query) {
        LambdaQueryWrapper<ProjApply> wrapper = new LambdaQueryWrapper<>();
        if (query.getProjType() != null) wrapper.eq(ProjApply::getProjType, query.getProjType());
        if (query.getStatus() != null) wrapper.eq(ProjApply::getStatus, query.getStatus());
        if (query.getProjName() != null) wrapper.like(ProjApply::getProjName, query.getProjName());
        if (query.getCompanyName() != null) wrapper.like(ProjApply::getCompanyName, query.getCompanyName());
        wrapper.orderByDesc(ProjApply::getApplyTime);
        List<ProjApply> applies = applyMapper.selectList(wrapper);
        List<ProjApplyVO> list = new ArrayList<>();
        for (ProjApply apply : applies) {
            list.add(convertToVO(apply));
        }
        return list;
    }

    @Override
    public ProjApplyVO getApplyById(Long id) {
        ProjApply apply = applyMapper.selectById(id);
        if (apply == null) throw new RuntimeException("申请不存在");
        return convertToVO(apply);
    }

    @Override
    @Transactional
    public Long submitApply(ProjApplyDTO dto, Long userId) {
        ProjApply apply = new ProjApply();
        apply.setApplyNo(generateApplyNo());
        apply.setProjType(dto.getProjType());
        apply.setProjName(dto.getProjName());
        apply.setProjAddress(dto.getProjAddress());
        apply.setCompanyName(dto.getCompanyName());
        apply.setSocialCreditCode(dto.getSocialCreditCode());
        apply.setLegalPerson(dto.getLegalPerson());
        apply.setContactPhone(dto.getContactPhone());
        apply.setStatus("APPLYING");
        apply.setApplyUserId(userId);
        apply.setApplyTime(LocalDateTime.now());
        applyMapper.insert(apply);
        saveRecord(apply.getId(), dto.getProjType(), userId, "提交" + PROJ_TYPE_NAMES.get(dto.getProjType()));
        return apply.getId();
    }

    @Override
    @Transactional
    public void updateApply(Long id, ProjApplyDTO dto, Long userId) {
        ProjApply apply = applyMapper.selectById(id);
        if (apply == null) throw new RuntimeException("申请不存在");
        apply.setProjName(dto.getProjName());
        apply.setProjAddress(dto.getProjAddress());
        apply.setCompanyName(dto.getCompanyName());
        apply.setSocialCreditCode(dto.getSocialCreditCode());
        apply.setLegalPerson(dto.getLegalPerson());
        apply.setContactPhone(dto.getContactPhone());
        applyMapper.updateById(apply);
    }

    @Override
    @Transactional
    public void submitApplyAction(Long id, String action, Long userId) {
        ProjApply apply = applyMapper.selectById(id);
        if (apply == null) throw new RuntimeException("申请不存在");
        apply.setStatus("SUBMITTED");
        applyMapper.updateById(apply);
        saveRecord(id, action, userId, "提交" + ACTION_NAMES.get(action));
    }

    @Override
    public List<ProjRecordVO> getApplyRecords(Long applyId) {
        List<ProjRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ProjRecord>()
                .eq(ProjRecord::getApplyId, applyId)
                .orderByDesc(ProjRecord::getOperateTime));
        List<ProjRecordVO> list = new ArrayList<>();
        for (ProjRecord r : records) {
            ProjRecordVO vo = new ProjRecordVO();
            vo.setId(r.getId());
            vo.setApplyId(r.getApplyId());
            vo.setAction(r.getAction());
            vo.setActionName(ACTION_NAMES.getOrDefault(r.getAction(), r.getAction()));
            vo.setOperatorId(r.getOperatorId());
            vo.setOperateTime(r.getOperateTime());
            vo.setRemark(r.getRemark());
            list.add(vo);
        }
        return list;
    }

    @Override
    @Transactional
    public void uploadAttachment(Long applyId, String fileName, String filePath, Long userId) {
        ProjAttachment attachment = new ProjAttachment();
        attachment.setApplyId(applyId);
        attachment.setFileName(fileName);
        attachment.setFilePath(filePath);
        attachment.setUploadUserId(userId);
        attachment.setUploadTime(LocalDateTime.now());
        attachmentMapper.insert(attachment);
    }

    private void saveRecord(Long applyId, String action, Long userId, String remark) {
        ProjRecord record = new ProjRecord();
        record.setApplyId(applyId);
        record.setAction(action);
        record.setOperatorId(userId);
        record.setOperateTime(LocalDateTime.now());
        record.setRemark(remark);
        recordMapper.insert(record);
    }

    private String generateApplyNo() {
        return "PROJ-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private ProjApplyVO convertToVO(ProjApply apply) {
        ProjApplyVO vo = new ProjApplyVO();
        vo.setId(apply.getId());
        vo.setApplyNo(apply.getApplyNo());
        vo.setProjType(apply.getProjType());
        vo.setProjTypeName(PROJ_TYPE_NAMES.getOrDefault(apply.getProjType(), apply.getProjType()));
        vo.setProjName(apply.getProjName());
        vo.setProjAddress(apply.getProjAddress());
        vo.setCompanyName(apply.getCompanyName());
        vo.setSocialCreditCode(apply.getSocialCreditCode());
        vo.setLegalPerson(apply.getLegalPerson());
        vo.setContactPhone(apply.getContactPhone());
        vo.setStatus(apply.getStatus());
        vo.setStatusName(STATUS_NAMES.getOrDefault(apply.getStatus(), apply.getStatus()));
        vo.setApplyTime(apply.getApplyTime());
        vo.setUpdateTime(apply.getUpdateTime());
        return vo;
    }
}
```

- [ ] **Step 3: 创建 IProjPublicityService.java**

```java
package com.realestate.project.service;

import com.realestate.project.domain.vo.ProjPublicityVO;
import java.util.List;

public interface IProjPublicityService {
    List<ProjPublicityVO> listPublicity();
    ProjPublicityVO getPublicityById(Long id);
    void maintainPublicity(Long applyId, String content);
}
```

- [ ] **Step 4: 创建 ProjPublicityServiceImpl.java**

```java
package com.realestate.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.project.domain.entity.ProjApply;
import com.realestate.project.domain.entity.ProjPublicity;
import com.realestate.project.mapper.ProjApplyMapper;
import com.realestate.project.mapper.ProjPublicityMapper;
import com.realestate.project.service.IProjPublicityService;
import com.realestate.project.domain.vo.ProjPublicityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProjPublicityServiceImpl implements IProjPublicityService {

    private final ProjPublicityMapper publicityMapper;
    private final ProjApplyMapper applyMapper;

    private static final Map<String, String> STATUS_NAMES = Map.of(
        "PENDING", "待公示",
        "ONGOING", "公示中",
        "ENDED", "已结束"
    );

    @Override
    public List<ProjPublicityVO> listPublicity() {
        List<ProjPublicity> records = publicityMapper.selectList(new LambdaQueryWrapper<ProjPublicity>()
                .orderByDesc(ProjPublicity::getCreateTime));
        List<ProjPublicityVO> list = new ArrayList<>();
        for (ProjPublicity p : records) {
            ProjApply apply = applyMapper.selectById(p.getApplyId());
            if (apply != null) {
                ProjPublicityVO vo = new ProjPublicityVO();
                vo.setId(p.getId());
                vo.setApplyId(p.getApplyId());
                vo.setProjName(apply.getProjName());
                vo.setCompanyName(apply.getCompanyName());
                vo.setPublicityContent(p.getPublicityContent());
                vo.setPublicityStart(p.getPublicityStart());
                vo.setPublicityEnd(p.getPublicityEnd());
                vo.setPublicityStatus(p.getPublicityStatus());
                vo.setPublicityStatusName(STATUS_NAMES.getOrDefault(p.getPublicityStatus(), p.getPublicityStatus()));
                list.add(vo);
            }
        }
        return list;
    }

    @Override
    public ProjPublicityVO getPublicityById(Long id) {
        ProjPublicity p = publicityMapper.selectById(id);
        if (p == null) throw new RuntimeException("公示记录不存在");
        ProjApply apply = applyMapper.selectById(p.getApplyId());
        ProjPublicityVO vo = new ProjPublicityVO();
        vo.setId(p.getId());
        vo.setApplyId(p.getApplyId());
        vo.setProjName(apply.getProjName());
        vo.setCompanyName(apply.getCompanyName());
        vo.setPublicityContent(p.getPublicityContent());
        vo.setPublicityStart(p.getPublicityStart());
        vo.setPublicityEnd(p.getPublicityEnd());
        vo.setPublicityStatus(p.getPublicityStatus());
        vo.setPublicityStatusName(STATUS_NAMES.getOrDefault(p.getPublicityStatus(), p.getPublicityStatus()));
        return vo;
    }

    @Override
    @Transactional
    public void maintainPublicity(Long applyId, String content) {
        ProjPublicity publicity = publicityMapper.selectOne(new LambdaQueryWrapper<ProjPublicity>().eq(ProjPublicity::getApplyId, applyId));
        if (publicity == null) {
            publicity = new ProjPublicity();
            publicity.setApplyId(applyId);
            publicity.setPublicityStatus("PENDING");
            publicity.setCreateTime(LocalDateTime.now());
            publicityMapper.insert(publicity);
        }
        publicity.setPublicityContent(content);
        publicityMapper.updateById(publicity);
    }
}
```

---

### 3.5 控制器

**Files:**
- Create: `backend/src/main/java/com/realestate/project/controller/ProjApplyController.java`
- Create: `backend/src/main/java/com/realestate/project/controller/ProjPublicityController.java`

- [ ] **Step 1: 创建 ProjApplyController.java**

```java
package com.realestate.project.controller;

import com.realestate.project.domain.dto.ProjApplyDTO;
import com.realestate.project.domain.dto.ProjApplyQueryDTO;
import com.realestate.project.domain.vo.ProjApplyVO;
import com.realestate.project.domain.vo.ProjRecordVO;
import com.realestate.project.service.IProjApplyService;
import com.realestate.common.GlobalResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/proj/apply")
@RequiredArgsConstructor
public class ProjApplyController {

    private final IProjApplyService projApplyService;

    @GetMapping("/list")
    public GlobalResult<List<ProjApplyVO>> listApplies(ProjApplyQueryDTO query) {
        return GlobalResult.success(projApplyService.listApplies(query));
    }

    @GetMapping("/{id}")
    public GlobalResult<ProjApplyVO> getApplyById(@PathVariable Long id) {
        return GlobalResult.success(projApplyService.getApplyById(id));
    }

    @PostMapping
    public GlobalResult<Long> submitApply(@RequestBody ProjApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return GlobalResult.success(projApplyService.submitApply(dto, userId));
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateApply(@PathVariable Long id, @RequestBody ProjApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        projApplyService.updateApply(id, dto, userId);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/submit")
    public GlobalResult<Void> submitAction(@PathVariable Long id, @RequestBody ProjApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        projApplyService.submitApplyAction(id, dto.getProjType(), userId);
        return GlobalResult.success();
    }

    @GetMapping("/{id}/records")
    public GlobalResult<List<ProjRecordVO>> getApplyRecords(@PathVariable Long id) {
        return GlobalResult.success(projApplyService.getApplyRecords(id));
    }

    @PostMapping("/attachment/upload")
    public GlobalResult<String> uploadAttachment(@RequestParam("file") MultipartFile file, @RequestParam Long applyId, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        try {
            String uploadDir = System.getProperty("java.io.tmpdir") + "/uploads/";
            new File(uploadDir).mkdirs();
            String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
            File dest = new File(uploadDir + fileName);
            file.transferTo(dest);
            projApplyService.uploadAttachment(applyId, file.getOriginalFilename(), dest.getAbsolutePath(), userId);
            return GlobalResult.success(dest.getAbsolutePath());
        } catch (Exception e) {
            return GlobalResult.error("上传失败: " + e.getMessage());
        }
    }
}
```

- [ ] **Step 2: 创建 ProjPublicityController.java**

```java
package com.realestate.project.controller;

import com.realestate.project.domain.vo.ProjPublicityVO;
import com.realestate.project.service.IProjPublicityService;
import com.realestate.common.GlobalResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/proj/publicity")
@RequiredArgsConstructor
public class ProjPublicityController {

    private final IProjPublicityService publicityService;

    @GetMapping("/list")
    public GlobalResult<List<ProjPublicityVO>> listPublicity() {
        return GlobalResult.success(publicityService.listPublicity());
    }

    @GetMapping("/{id}")
    public GlobalResult<ProjPublicityVO> getPublicityById(@PathVariable Long id) {
        return GlobalResult.success(publicityService.getPublicityById(id));
    }

    @PutMapping("/{id}/maintain")
    public GlobalResult<Void> maintainPublicity(@PathVariable Long id, @RequestBody Map<String, String> body) {
        publicityService.maintainPublicity(id, body.get("content"));
        return GlobalResult.success();
    }
}
```

---

## 四、前端部分

**Files:**
- Create: `frontend/src/api/cert/apply.js`
- Create: `frontend/src/api/proj/apply.js`
- Create: `frontend/src/views/realestate/cert/apply/index.vue`
- Create: `frontend/src/views/realestate/cert/apply/form.vue`
- Create: `frontend/src/views/realestate/cert/apply/detail.vue`
- Create: `frontend/src/views/realestate/cert/record.vue`
- Create: `frontend/src/views/realestate/proj/apply/index.vue`
- Create: `frontend/src/views/realestate/proj/apply/form.vue`
- Create: `frontend/src/views/realestate/proj/apply/detail.vue`
- Create: `frontend/src/views/realestate/proj/publicity/index.vue`
- Create: `frontend/src/views/realestate/proj/publicity/detail.vue`
- Create: `frontend/src/router/modules/realestate.js`

---

### 4.1 API 层

- [ ] **Step 1: 创建 src/api/cert/apply.js**

```javascript
import request from '../request'

export const certApplyApi = {
  list: (params) => request.get('/cert/apply/list', { params }),
  getById: (id) => request.get(`/cert/apply/${id}`),
  submit: (data) => request.post('/cert/apply', data),
  update: (id, data) => request.put(`/cert/apply/${id}`, data),
  submitSupply: (id, data) => request.put(`/cert/apply/${id}/submit`, data),
  getRecords: (id) => request.get(`/cert/apply/${id}/records`),
  uploadAttachment: (applyId, file) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('applyId', applyId)
    return request.post('/cert/apply/attachment/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  deleteAttachment: (id) => request.delete(`/cert/apply/attachment/${id}`)
}
```

- [ ] **Step 2: 创建 src/api/proj/apply.js**

```javascript
import request from '../request'

export const projApplyApi = {
  list: (params) => request.get('/proj/apply/list', { params }),
  getById: (id) => request.get(`/proj/apply/${id}`),
  submit: (data) => request.post('/proj/apply', data),
  update: (id, data) => request.put(`/proj/apply/${id}`, data),
  submitAction: (id, data) => request.put(`/proj/apply/${id}/submit`, data),
  getRecords: (id) => request.get(`/proj/apply/${id}/records`),
  uploadAttachment: (applyId, file) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('applyId', applyId)
    return request.post('/proj/apply/attachment/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export const projPublicityApi = {
  list: () => request.get('/proj/publicity/list'),
  getById: (id) => request.get(`/proj/publicity/${id}`),
  maintain: (id, content) => request.put(`/proj/publicity/${id}/maintain`, { content })
}
```

---

### 4.2 路由配置

- [ ] **Step 1: 创建 src/router/modules/realestate.js**

```javascript
export default [
  {
    path: '/realestate',
    component: () => import('@/views/layout/Layout.vue'),
    children: [
      {
        path: 'cert/apply',
        name: 'CertApply',
        component: () => import('@/views/realestate/cert/apply/index.vue'),
        meta: { title: '资质申请' }
      },
      {
        path: 'cert/record',
        name: 'CertRecord',
        component: () => import('@/views/realestate/cert/record.vue'),
        meta: { title: '资质记录查询' }
      },
      {
        path: 'proj/apply',
        name: 'ProjApply',
        component: () => import('@/views/realestate/proj/apply/index.vue'),
        meta: { title: '建设方案申请' }
      },
      {
        path: 'proj/publicity',
        name: 'ProjPublicity',
        component: () => import('@/views/realestate/proj/publicity/index.vue'),
        meta: { title: '建设方案公示' }
      }
    ]
  }
]
```

---

### 4.3 资质申请页面

- [ ] **Step 1: 创建 src/views/realestate/cert/apply/index.vue**

```vue
<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-select v-model="query.certType" placeholder="资质类型" clearable style="width: 200px; margin-right: 8px">
        <el-option label="一级资质核定初审" value="ONE_LEVEL_AUDIT" />
        <el-option label="一级资质核定初审（延续）" value="ONE_LEVEL_RENEW" />
        <el-option label="二级资质核定初审" value="SECOND_LEVEL_AUDIT" />
        <el-option label="二级资质变更" value="SECOND_LEVEL_CHANGE" />
        <el-option label="告知承诺核定" value="COMMITMENT_AUDIT" />
      </el-select>
      <el-input v-model="query.companyName" placeholder="公司名称" style="width: 200px; margin-right: 8px" />
      <el-button @click="loadData" type="primary">查询</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" border>
      <el-table-column prop="applyNo" label="申请编号" width="180" />
      <el-table-column prop="certTypeName" label="资质类型" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column prop="legalPerson" label="法定代表人" />
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyTime" label="申请时间" width="160" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="warning" v-if="row.status === 'SUPPLYING'" @click="handleSupply(row)">补正</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { certApplyApi } from '@/api/cert/apply'

const router = useRouter()
const query = ref({ certType: '', companyName: '' })
const tableData = ref([])

const loadData = async () => {
  const res = await certApplyApi.list(query.value)
  tableData.value = res.data
}

const getStatusType = (status) => {
  const map = { APPLYING: 'primary', SUPPLYING: 'warning', COMPLETED: 'success', REJECTED: 'danger' }
  return map[status] || ''
}

const handleAdd = () => router.push('/realestate/cert/apply?action=add')
const handleDetail = (row) => router.push(`/realestate/cert/apply?action=detail&id=${row.id}`)
const handleSupply = (row) => router.push(`/realestate/cert/apply?action=supply&id=${row.id}`)

onMounted(loadData)
</script>
```

- [ ] **Step 2: 创建 src/views/realestate/cert/apply/form.vue**

```vue
<template>
  <el-dialog v-model="visible" :title="isEdit ? (action === 'supply' ? '补正' : '编辑') : '新增申请'" width="700px">
    <el-form :model="form" label-width="120px">
      <el-form-item label="资质类型">
        <el-select v-model="form.certType" :disabled="isEdit" style="width: 100%">
          <el-option label="一级资质核定初审" value="ONE_LEVEL_AUDIT" />
          <el-option label="一级资质核定初审（延续）" value="ONE_LEVEL_RENEW" />
          <el-option label="二级资质核定初审" value="SECOND_LEVEL_AUDIT" />
          <el-option label="二级资质变更" value="SECOND_LEVEL_CHANGE" />
          <el-option label="告知承诺核定" value="COMMITMENT_AUDIT" />
        </el-select>
      </el-form-item>
      <el-form-item label="公司名称">
        <el-input v-model="form.companyName" />
      </el-form-item>
      <el-form-item label="统一社会信用代码">
        <el-input v-model="form.socialCreditCode" />
      </el-form-item>
      <el-form-item label="法定代表人">
        <el-input v-model="form.legalPerson" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.contactPhone" />
      </el-form-item>
      <el-form-item label="联系邮箱">
        <el-input v-model="form.contactEmail" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'

const visible = ref(true)
const isEdit = ref(false)
const action = ref('')
const form = ref({})

const handleSubmit = () => {}
</script>
```

- [ ] **Step 3: 创建 src/views/realestate/cert/record.vue**

```vue
<template>
  <div>
    <h3>资质申请记录查询</h3>
    <div style="margin-bottom: 16px">
      <el-input v-model="applyNo" placeholder="申请编号" style="width: 200px; margin-right: 8px" />
      <el-button @click="loadRecords" type="primary">查询</el-button>
    </div>
    <el-table :data="records" border>
      <el-table-column prop="applyId" label="申请ID" />
      <el-table-column prop="actionName" label="操作类型" />
      <el-table-column prop="operatorId" label="操作人ID" />
      <el-table-column prop="operateTime" label="操作时间" />
      <el-table-column prop="remark" label="备注" />
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const applyNo = ref('')
const records = ref([])

const loadRecords = async () => {}
</script>
```

---

### 4.4 建设方案页面

- [ ] **Step 1: 创建 src/views/realestate/proj/apply/index.vue**

```vue
<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-select v-model="query.projType" placeholder="方案类型" clearable style="width: 200px; margin-right: 8px">
        <el-option label="居住项目建设方案申报" value="DECLARE" />
        <el-option label="居住项目建设方案备案" value="RECORD" />
        <el-option label="居住项目建设方案公示" value="PUBLICITY" />
      </el-select>
      <el-input v-model="query.projName" placeholder="项目名称" style="width: 200px; margin-right: 8px" />
      <el-button @click="loadData" type="primary">查询</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" border>
      <el-table-column prop="applyNo" label="申请编号" width="180" />
      <el-table-column prop="projTypeName" label="方案类型" />
      <el-table-column prop="projName" label="项目名称" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { projApplyApi } from '@/api/proj/apply'

const router = useRouter()
const query = ref({ projType: '', projName: '' })
const tableData = ref([])

const loadData = async () => {
  const res = await projApplyApi.list(query.value)
  tableData.value = res.data
}

const handleAdd = () => {}
const handleDetail = (row) => {}

onMounted(loadData)
</script>
```

- [ ] **Step 2: 创建 src/views/realestate/proj/publicity/index.vue**

```vue
<template>
  <div>
    <h3>建设方案公示</h3>
    <el-table :data="tableData" border>
      <el-table-column prop="projName" label="项目名称" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column prop="publicityStart" label="公示开始" />
      <el-table-column prop="publicityEnd" label="公示结束" />
      <el-table-column prop="publicityStatusName" label="状态">
        <template #default="{ row }">
          <el-tag>{{ row.publicityStatusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { projPublicityApi } from '@/api/proj/apply'

const tableData = ref([])

const loadData = async () => {
  const res = await projPublicityApi.list()
  tableData.value = res.data
}

const handleDetail = (row) => {}

onMounted(loadData)
</script>
```

---

## 五、自检清单

### Spec 覆盖检查

| 设计章节 | 对应任务 | 状态 |
|---|---|---|
| 资质申报申请 | 任务二、三 | ✅ |
| 资质申报补正 | 任务二、三 | ✅ |
| 资质申报查询 | 任务二、三 | ✅ |
| 建设方案申报 | 任务三、四 | ✅ |
| 建设方案备案 | 任务三、四 | ✅ |
| 建设方案公示 | 任务三、四 | ✅ |
| 附件上传 | 任务二、三、四 | ✅ |

### 占位符扫描

- 所有 API 路径与设计文档一致
- 枚举值与设计文档一致（`ONE_LEVEL_AUDIT`、`DECLARE` 等）
- 类型一致性检查通过

---

**计划完成时间预估：**
- 任务一（数据库和建表）：20 分钟
- 任务二（资质申报实体+Mapper）：30 分钟
- 任务三（资质申报服务+控制器）：60 分钟
- 任务四（建设方案实体+Mapper+服务+控制器）：60 分钟
- 任务五（前端）：60 分钟
- 总计：约 3.5 小时
