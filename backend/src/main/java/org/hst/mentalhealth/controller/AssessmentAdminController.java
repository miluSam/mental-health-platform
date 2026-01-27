package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.AssessmentStatsVO;
import org.hst.mentalhealth.service.AssessmentAdminService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员-测评管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/assessments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AssessmentAdminController {
    
    private final AssessmentAdminService assessmentAdminService;
    
    /**
     * 获取测评统计数据
     */
    @GetMapping("/stats")
    public Result<AssessmentStatsVO> getAssessmentStats() {
        try {
            AssessmentStatsVO stats = assessmentAdminService.getAssessmentStats();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取测评统计失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取指定年级的风险分布
     */
    @GetMapping("/stats/grade/{grade}")
    public Result<AssessmentStatsVO.GradeStatsVO> getRiskDistributionByGrade(@PathVariable String grade) {
        try {
            AssessmentStatsVO.GradeStatsVO stats = assessmentAdminService.getRiskDistributionByGrade(grade);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取年级风险分布失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 统计总参与人数
     */
    @GetMapping("/count/participants")
    public Result<Long> countTotalParticipants() {
        try {
            Long count = assessmentAdminService.countTotalParticipants();
            return Result.success(count);
        } catch (Exception e) {
            log.error("统计参与人数失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 统计已完成测评数
     */
    @GetMapping("/count/completed")
    public Result<Long> countCompletedAssessments() {
        try {
            Long count = assessmentAdminService.countCompletedAssessments();
            return Result.success(count);
        } catch (Exception e) {
            log.error("统计完成测评数失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 处理测评数据异常
     */
    @PostMapping("/{assessmentId}/abnormal")
    public Result<String> handleAbnormalAssessment(
            @PathVariable Long assessmentId,
            @RequestParam String reason) {
        try {
            assessmentAdminService.handleAbnormalAssessment(assessmentId, reason);
            return Result.success("异常数据已处理");
        } catch (Exception e) {
            log.error("处理异常数据失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
