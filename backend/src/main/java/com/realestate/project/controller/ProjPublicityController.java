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