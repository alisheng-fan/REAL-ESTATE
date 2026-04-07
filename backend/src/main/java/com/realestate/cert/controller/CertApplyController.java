package com.realestate.cert.controller;

import com.realestate.cert.domain.dto.CertApplyDTO;
import com.realestate.cert.domain.dto.CertApplyQueryDTO;
import com.realestate.cert.domain.vo.CertApplyVO;
import com.realestate.cert.domain.vo.CertRecordVO;
import com.realestate.cert.service.ICertApplyService;
import com.realestate.common.GlobalResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cert/apply")
@RequiredArgsConstructor
public class CertApplyController {

    private final ICertApplyService certApplyService;

    @GetMapping("/list")
    public GlobalResult<List<CertApplyVO>> listApplies(CertApplyQueryDTO query) {
        return GlobalResult.success(certApplyService.listApplies(query));
    }

    @GetMapping("/{id}")
    public GlobalResult<CertApplyVO> getApplyById(@PathVariable Long id) {
        return GlobalResult.success(certApplyService.getApplyById(id));
    }

    @PostMapping
    public GlobalResult<Long> submitApply(@RequestBody CertApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return GlobalResult.success(certApplyService.submitApply(dto, userId));
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateApply(@PathVariable Long id, @RequestBody CertApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        certApplyService.updateApply(id, dto, userId);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/submit")
    public GlobalResult<Void> submitSupply(@PathVariable Long id, @RequestBody CertApplyDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        certApplyService.submitSupply(id, dto, userId);
        return GlobalResult.success();
    }

    @GetMapping("/records/by-apply-no")
    public GlobalResult<List<CertRecordVO>> getRecordsByApplyNo(@RequestParam String applyNo) {
        CertApplyVO apply = certApplyService.getApplyByApplyNo(applyNo);
        return GlobalResult.success(certApplyService.getApplyRecords(apply.getId()));
    }

    @GetMapping("/{id}/records")
    public GlobalResult<List<CertRecordVO>> getApplyRecords(@PathVariable Long id) {
        return GlobalResult.success(certApplyService.getApplyRecords(id));
    }

    @GetMapping("/records/all")
    public GlobalResult<List<CertRecordVO>> getAllRecords() {
        return GlobalResult.success(certApplyService.getAllRecords());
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
            certApplyService.uploadAttachment(applyId, file.getOriginalFilename(), dest.getAbsolutePath(), userId);
            return GlobalResult.success(dest.getAbsolutePath());
        } catch (Exception e) {
            return GlobalResult.error("上传失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/attachment/{id}")
    public GlobalResult<Void> deleteAttachment(@PathVariable Long id) {
        certApplyService.deleteAttachment(id);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteApply(@PathVariable Long id) {
        certApplyService.deleteApply(id);
        return GlobalResult.success();
    }
}