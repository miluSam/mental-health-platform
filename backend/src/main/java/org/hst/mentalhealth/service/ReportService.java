package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.ReportVO;
import java.util.List;

/**
 * 报告服务接口
 */
public interface ReportService {
    
    /**
     * 根据测评ID获取报告
     */
    ReportVO getReportByAssessmentId(Long userId, Long assessmentId);
    
    /**
     * 获取用户所有报告列表
     */
    List<ReportVO> getUserReports(Long userId);
    
    /**
     * 根据风险等级筛选报告
     */
    List<ReportVO> getUserReportsByRiskLevel(Long userId, String riskLevel);
    
    /**
     * 生成测评报告（测评完成后调用）
     */
    ReportVO generateReport(Long assessmentId);
}
