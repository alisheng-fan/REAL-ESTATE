package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.DeptDTO;
import com.realestate.system.domain.vo.DeptVO;
import com.realestate.system.service.IDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class DeptController {

    private final IDeptService deptService;

    @GetMapping("/list")
    public GlobalResult<List<DeptVO>> getDeptTree() {
        return GlobalResult.success(deptService.getDeptTree());
    }

    @GetMapping("/{id}")
    public GlobalResult<DeptVO> getDeptById(@PathVariable Long id) {
        return GlobalResult.success(deptService.getDeptById(id));
    }

    @PostMapping
    public GlobalResult<Void> addDept(@RequestBody DeptDTO dto) {
        deptService.addDept(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateDept(@PathVariable Long id, @RequestBody DeptDTO dto) {
        dto.setId(id);
        deptService.updateDept(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteDept(@PathVariable Long id) {
        deptService.deleteDept(id);
        return GlobalResult.success();
    }
}