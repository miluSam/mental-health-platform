package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.CertificationDTO;
import org.hst.mentalhealth.service.CertificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教师认证申请控制器
 */
@RestController
@RequestMapping("/teacher/certification")
@RequiredArgsConstructor
public class TeacherCertificationController {
    
    private final CertificationService certificationService;
    
    /**
     * 提交认证申请
     */
    @PostMapping("/apply")
    public Result<String> submitApplication(Authentication authentication,
                                            @RequestBody CertificationDTO.ApplyRequest request) {
        Long userId = Long.parseLong(authentication.getPrincipal().toString());
        certificationService.submitApplication(userId, request);
        return Result.success("申请提交成功，请等待审核");
    }
    
    /**
     * 获取我的认证申请列表
     */
    @GetMapping("/my-applications")
    public Result<List<CertificationDTO.CertificationVO>> getMyApplications(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getPrincipal().toString());
        return Result.success(certificationService.getMyApplications(userId));
    }
    
    /**
     * 获取申请详情
     */
    @GetMapping("/{id}")
    public Result<CertificationDTO.CertificationVO> getApplicationDetail(@PathVariable Long id) {
        return Result.success(certificationService.getApplicationDetail(id));
    }
}
