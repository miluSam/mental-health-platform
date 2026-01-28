package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.CertificationDTO;
import org.hst.mentalhealth.service.CertificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员认证审核控制器
 */
@RestController
@RequestMapping("/admin/certification")
@RequiredArgsConstructor
public class AdminCertificationController {
    
    private final CertificationService certificationService;
    
    /**
     * 获取认证申请列表
     */
    @GetMapping("/list")
    public Result<PageResult<CertificationDTO.CertificationVO>> getApplicationList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String certificationType,
            @RequestParam(required = false) String keyword) {
        
        CertificationDTO.QueryRequest request = new CertificationDTO.QueryRequest();
        request.setPage(page);
        request.setSize(size);
        request.setStatus(status);
        request.setCertificationType(certificationType);
        request.setKeyword(keyword);
        
        return Result.success(certificationService.getApplicationList(request));
    }
    
    /**
     * 获取申请详情
     */
    @GetMapping("/{id}")
    public Result<CertificationDTO.CertificationVO> getApplicationDetail(@PathVariable Long id) {
        return Result.success(certificationService.getApplicationDetail(id));
    }
    
    /**
     * 审核认证申请
     */
    @PostMapping("/review")
    public Result<String> reviewApplication(Authentication authentication,
                                            @RequestBody CertificationDTO.ReviewRequest request) {
        Long reviewerId = Long.parseLong(authentication.getPrincipal().toString());
        certificationService.reviewApplication(reviewerId, request);
        return Result.success("审核完成");
    }
    
    /**
     * 获取待审核数量
     */
    @GetMapping("/pending-count")
    public Result<Long> getPendingCount() {
        return Result.success(certificationService.getPendingCount());
    }
}
