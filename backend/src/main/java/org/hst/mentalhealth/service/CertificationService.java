package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.CertificationDTO;

import java.util.List;

/**
 * 认证申请服务接口
 */
public interface CertificationService {
    
    /**
     * 教师提交认证申请
     */
    void submitApplication(Long userId, CertificationDTO.ApplyRequest request);
    
    /**
     * 获取教师自己的认证申请列表
     */
    List<CertificationDTO.CertificationVO> getMyApplications(Long userId);
    
    /**
     * 获取认证申请详情
     */
    CertificationDTO.CertificationVO getApplicationDetail(Long certificationId);
    
    /**
     * 管理员查询认证申请列表
     */
    PageResult<CertificationDTO.CertificationVO> getApplicationList(CertificationDTO.QueryRequest request);
    
    /**
     * 管理员审核认证申请
     */
    void reviewApplication(Long reviewerId, CertificationDTO.ReviewRequest request);
    
    /**
     * 获取待审核数量
     */
    Long getPendingCount();
    
    /**
     * 获取用户已通过的认证列表
     */
    List<CertificationDTO.CertificationVO> getApprovedCertifications(Long userId);
}
