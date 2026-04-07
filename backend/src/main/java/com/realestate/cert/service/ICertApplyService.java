package com.realestate.cert.service;

import com.realestate.cert.domain.dto.CertApplyDTO;
import com.realestate.cert.domain.dto.CertApplyQueryDTO;
import com.realestate.cert.domain.vo.CertApplyVO;
import com.realestate.cert.domain.vo.CertRecordVO;
import java.util.List;

public interface ICertApplyService {
    List<CertApplyVO> listApplies(CertApplyQueryDTO query);
    CertApplyVO getApplyById(Long id);
    CertApplyVO getApplyByApplyNo(String applyNo);
    Long submitApply(CertApplyDTO dto, Long userId);
    void updateApply(Long id, CertApplyDTO dto, Long userId);
    void submitSupply(Long id, CertApplyDTO dto, Long userId);
    List<CertRecordVO> getApplyRecords(Long applyId);
    List<CertRecordVO> getAllRecords();
    void uploadAttachment(Long applyId, String fileName, String filePath, Long userId);
    void deleteAttachment(Long attachmentId);
    void deleteApply(Long applyId);
}