package com.realestate.cert.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.cert.domain.dto.CertApplyDTO;
import com.realestate.cert.domain.dto.CertApplyQueryDTO;
import com.realestate.cert.domain.dto.CertDetailDTO;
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
        List<CertApplyDetail> details = detailMapper.selectList(new LambdaQueryWrapper<CertApplyDetail>().eq(CertApplyDetail::getApplyId, id));
        vo.setDetails(details.stream().map(d -> {
            CertApplyVO.CertDetailVO dv = new CertApplyVO.CertDetailVO();
            dv.setItemKey(d.getItemKey());
            dv.setItemValue(d.getItemValue());
            dv.setItemType(d.getItemType());
            return dv;
        }).toList());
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
    public CertApplyVO getApplyByApplyNo(String applyNo) {
        CertApply apply = applyMapper.selectOne(new LambdaQueryWrapper<CertApply>().eq(CertApply::getApplyNo, applyNo));
        if (apply == null) throw new RuntimeException("申请不存在");
        return getApplyById(apply.getId());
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
    public List<CertRecordVO> getAllRecords() {
        List<CertRecord> records = recordMapper.selectList(new LambdaQueryWrapper<CertRecord>()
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

    @Override
    public void deleteApply(Long applyId) {
        applyMapper.deleteById(applyId);
    }

    private void saveDetails(Long applyId, List<CertDetailDTO> details) {
        if (details == null) return;
        for (CertDetailDTO d : details) {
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