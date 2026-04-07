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
    void deleteApply(Long applyId);
}