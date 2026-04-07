package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.DeptDTO;
import com.realestate.system.domain.vo.DeptVO;
import com.realestate.system.domain.entity.SysDept;
import com.realestate.system.mapper.SysDeptMapper;
import com.realestate.system.service.IDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements IDeptService {

    private final SysDeptMapper deptMapper;

    @Override
    public List<DeptVO> getDeptTree() {
        List<SysDept> allDepts = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getStatus, 1)
                .orderByAsc(SysDept::getSort));
        return buildTree(allDepts);
    }

    private List<DeptVO> buildTree(List<SysDept> depts) {
        Map<Long, List<SysDept>> childrenMap = depts.stream()
                .filter(d -> d.getParentId() != null && d.getParentId() != 0)
                .collect(Collectors.groupingBy(SysDept::getParentId));
        List<DeptVO> rootDepts = new ArrayList<>();
        for (SysDept dept : depts) {
            if (dept.getParentId() == null || dept.getParentId() == 0) {
                DeptVO vo = convertToVO(dept);
                vo.setChildren(buildChildren(dept.getId(), childrenMap));
                rootDepts.add(vo);
            }
        }
        return rootDepts;
    }

    private List<DeptVO> buildChildren(Long parentId, Map<Long, List<SysDept>> childrenMap) {
        List<DeptVO> children = new ArrayList<>();
        List<SysDept> childDepts = childrenMap.get(parentId);
        if (childDepts != null) {
            for (SysDept dept : childDepts) {
                DeptVO vo = convertToVO(dept);
                vo.setChildren(buildChildren(dept.getId(), childrenMap));
                children.add(vo);
            }
        }
        return children;
    }

    private DeptVO convertToVO(SysDept dept) {
        DeptVO vo = new DeptVO();
        vo.setId(dept.getId());
        vo.setParentId(dept.getParentId());
        vo.setName(dept.getName());
        vo.setLeader(dept.getLeader());
        vo.setPhone(dept.getPhone());
        vo.setEmail(dept.getEmail());
        vo.setSort(dept.getSort());
        vo.setStatus(dept.getStatus());
        vo.setCreateTime(dept.getCreateTime());
        vo.setDistrict(dept.getDistrict());
        vo.setAddress(dept.getAddress());
        vo.setDepartmentCode(dept.getDepartmentCode());
        vo.setOrgType(dept.getOrgType());
        vo.setRemarks(dept.getRemarks());
        return vo;
    }

    @Override
    public DeptVO getDeptById(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) throw new RuntimeException("部门不存在");
        return convertToVO(dept);
    }

    @Override
    public void addDept(DeptDTO dto) {
        SysDept dept = new SysDept();
        dept.setParentId(dto.getParentId() != null ? dto.getParentId() : 0);
        dept.setName(dto.getName());
        dept.setLeader(dto.getLeader());
        dept.setPhone(dto.getPhone());
        dept.setEmail(dto.getEmail());
        dept.setSort(dto.getSort() != null ? dto.getSort() : 0);
        dept.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        dept.setDistrict(dto.getDistrict());
        dept.setAddress(dto.getAddress());
        dept.setDepartmentCode(dto.getDepartmentCode());
        dept.setOrgType(dto.getOrgType());
        dept.setRemarks(dto.getRemarks());
        deptMapper.insert(dept);
    }

    @Override
    public void updateDept(DeptDTO dto) {
        SysDept dept = deptMapper.selectById(dto.getId());
        if (dept == null) throw new RuntimeException("部门不存在");
        dept.setName(dto.getName());
        dept.setLeader(dto.getLeader());
        dept.setPhone(dto.getPhone());
        dept.setEmail(dto.getEmail());
        dept.setSort(dto.getSort());
        dept.setStatus(dto.getStatus());
        dept.setDistrict(dto.getDistrict());
        dept.setAddress(dto.getAddress());
        dept.setDepartmentCode(dto.getDepartmentCode());
        dept.setOrgType(dto.getOrgType());
        dept.setRemarks(dto.getRemarks());
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional
    public void deleteDept(Long id) {
        deptMapper.delete(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getId, id)
                .or()
                .eq(SysDept::getParentId, id));
    }
}