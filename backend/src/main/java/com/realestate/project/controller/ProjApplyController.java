package com.realestate.project.controller;

import com.realestate.project.domain.dto.ProjApplyDTO;
import com.realestate.project.domain.dto.ProjApplyQueryDTO;
import com.realestate.project.domain.vo.ProjApplyVO;
import com.realestate.project.domain.vo.ProjRecordVO;
import com.realestate.project.service.IProjApplyService;
import com.realestate.common.GlobalResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/proj/apply")
@RequiredArgsConstructor
public class ProjApplyController {

    private final IProjApplyService projApplyService;

    @GetMapping("/list")
    public GlobalResult<List<ProjApplyVO>> listApplies(ProjApplyQueryDTO query) {
        return GlobalResult.success(projApplyService.listApplies(query));
    }

    @GetMapping("/{id}")
    public GlobalResult<ProjApplyVO> getApplyById(@PathVariable Long id) {
        return GlobalResult.success(projApplyService.getApplyById(id));
    }

    @PostMapping
    public GlobalResult<Long> submitApply(@RequestBody ProjApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return GlobalResult.success(projApplyService.submitApply(dto, userId));
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateApply(@PathVariable Long id, @RequestBody ProjApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        projApplyService.updateApply(id, dto, userId);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/submit")
    public GlobalResult<Void> submitAction(@PathVariable Long id, @RequestBody ProjApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        projApplyService.submitApplyAction(id, dto.getProjType(), userId);
        return GlobalResult.success();
    }

    @GetMapping("/{id}/records")
    public GlobalResult<List<ProjRecordVO>> getApplyRecords(@PathVariable Long id) {
        return GlobalResult.success(projApplyService.getApplyRecords(id));
    }

    @PostMapping("/attachment/upload")
    public GlobalResult<String> uploadAttachment(@RequestParam("file") MultipartFile file, @RequestParam Long applyId, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        try {
            String uploadDir = System.getProperty("java.io.tmpdir") + "/uploads/";
            new File(uploadDir).mkdirs();
            String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
            File dest = new File(uploadDir + fileName);
            file.transferTo(dest);
            projApplyService.uploadAttachment(applyId, file.getOriginalFilename(), dest.getAbsolutePath(), userId);
            return GlobalResult.success(dest.getAbsolutePath());
        } catch (Exception e) {
            return GlobalResult.error("上传失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteApply(@PathVariable Long id) {
        projApplyService.deleteApply(id);
        return GlobalResult.success();
    }
}