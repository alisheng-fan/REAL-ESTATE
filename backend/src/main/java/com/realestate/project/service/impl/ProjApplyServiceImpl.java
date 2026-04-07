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

    @Override
    public void deleteApply(Long applyId) {
        applyMapper.deleteById(applyId);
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