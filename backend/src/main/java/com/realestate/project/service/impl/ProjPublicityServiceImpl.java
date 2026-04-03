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