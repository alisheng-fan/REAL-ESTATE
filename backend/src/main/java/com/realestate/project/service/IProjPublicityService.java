package com.realestate.project.service;

import com.realestate.project.domain.vo.ProjPublicityVO;
import java.util.List;

public interface IProjPublicityService {
    List<ProjPublicityVO> listPublicity();
    ProjPublicityVO getPublicityById(Long id);
    void maintainPublicity(Long applyId, String content);
}