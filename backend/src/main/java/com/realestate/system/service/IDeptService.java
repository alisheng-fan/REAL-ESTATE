package com.realestate.system.service;

import com.realestate.system.domain.dto.DeptDTO;
import com.realestate.system.domain.vo.DeptVO;
import java.util.List;

public interface IDeptService {
    List<DeptVO> getDeptTree();
    DeptVO getDeptById(Long id);
    void addDept(DeptDTO dto);
    void updateDept(DeptDTO dto);
    void deleteDept(Long id);
}