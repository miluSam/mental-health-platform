package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.AssessmentStatsVO;

/**
 * 测评管理服务接口（管理员）
 */
public interface AssessmentAdminService {
    
    /**
     * 获取测评统计数据
     */
    AssessmentStatsVO getAssessmentStats();
    
    /**
     * 获取风险学生分布
     */
    AssessmentStatsVO.GradeStatsVO getRiskDistributionByGrade(String grade);
    
    /**
     * 统计总参与人数
     */
    Long countTotalParticipants();
    
    /**
     * 统计已完成测评数
     */
    Long countCompletedAssessments();
    
    /**
     * 处理测评数据异常
     */
    void handleAbnormalAssessment(Long assessmentId, String reason);
}
