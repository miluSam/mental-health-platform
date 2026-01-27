package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.ReportVO;
import org.hst.mentalhealth.service.ReportService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生报告控制器
 */
@RestController
@RequestMapping("/student/report")
@RequiredArgsConstructor
public class StudentReportController {
    
    private final ReportService reportService;
    
    /**
     * 获取用户所有报告列表
     */
    @GetMapping("/list")
    public Result<List<ReportVO>> getReportList(
            Authentication authentication,
            @RequestParam(required = false) String riskLevel) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<ReportVO> reports;
            if (riskLevel != null && !riskLevel.isEmpty() && !"all".equalsIgnoreCase(riskLevel)) {
                reports = reportService.getUserReportsByRiskLevel(userId, riskLevel);
            } else {
                reports = reportService.getUserReports(userId);
            }
            return Result.success(reports);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 根据测评ID获取报告详情
     */
    @GetMapping("/{assessmentId}")
    public Result<ReportVO> getReportDetail(
            Authentication authentication,
            @PathVariable Long assessmentId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            ReportVO report = reportService.getReportByAssessmentId(userId, assessmentId);
            return Result.success(report);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 重新生成报告
     */
    @PostMapping("/{assessmentId}/regenerate")
    public Result<ReportVO> regenerateReport(
            Authentication authentication,
            @PathVariable Long assessmentId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            // 先验证权限
            reportService.getReportByAssessmentId(userId, assessmentId);
            // 重新生成
            ReportVO report = reportService.generateReport(assessmentId);
            return Result.success(report);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
