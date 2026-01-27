package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.service.StudentAssessmentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 学生测评控制器
 */
@Slf4j
@RestController
@RequestMapping("/student/assessment")
@RequiredArgsConstructor
public class StudentAssessmentController {
    
    private final StudentAssessmentService studentAssessmentService;
    
    /**
     * 获取可用量表列表
     */
    @GetMapping("/scales")
    public Result<List<ScaleDetailVO>> getAvailableScales() {
        try {
            List<ScaleDetailVO> scales = studentAssessmentService.getAvailableScales();
            return Result.success(scales);
        } catch (Exception e) {
            log.error("获取量表列表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取量表详情
     */
    @GetMapping("/scales/{scaleId}")
    public Result<ScaleDetailVO> getScaleDetail(@PathVariable Long scaleId) {
        try {
            ScaleDetailVO scale = studentAssessmentService.getScaleDetail(scaleId);
            return Result.success(scale);
        } catch (Exception e) {
            log.error("获取量表详情失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 开始测评
     */
    @PostMapping("/start")
    public Result<AssessmentDetailVO> startAssessment(Authentication authentication,
                                                      @Valid @RequestBody StartAssessmentRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            AssessmentDetailVO assessment = studentAssessmentService.startAssessment(userId, request.getScaleId());
            return Result.success("测评开始成功", assessment);
        } catch (Exception e) {
            log.error("开始测评失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取测评详情（用于断点续答）
     */
    @GetMapping("/{assessmentId}")
    public Result<AssessmentDetailVO> getAssessmentDetail(Authentication authentication,
                                                          @PathVariable Long assessmentId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            AssessmentDetailVO assessment = studentAssessmentService.getAssessmentDetail(userId, assessmentId);
            return Result.success(assessment);
        } catch (Exception e) {
            log.error("获取测评详情失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 保存答案（支持断点续答）
     */
    @PostMapping("/save")
    public Result<String> saveAnswers(Authentication authentication,
                                      @Valid @RequestBody SubmitAnswerRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            studentAssessmentService.saveAnswers(userId, request);
            return Result.success("答案保存成功");
        } catch (Exception e) {
            log.error("保存答案失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 提交测评
     */
    @PostMapping("/{assessmentId}/submit")
    public Result<AssessmentDetailVO> submitAssessment(Authentication authentication,
                                                       @PathVariable Long assessmentId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            AssessmentDetailVO assessment = studentAssessmentService.submitAssessment(userId, assessmentId);
            return Result.success("测评提交成功", assessment);
        } catch (Exception e) {
            log.error("提交测评失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取进行中的测评列表
     */
    @GetMapping("/in-progress")
    public Result<List<AssessmentDetailVO>> getInProgressAssessments(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<AssessmentDetailVO> assessments = studentAssessmentService.getInProgressAssessments(userId);
            return Result.success(assessments);
        } catch (Exception e) {
            log.error("获取进行中测评列表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取已完成的测评列表
     */
    @GetMapping("/completed")
    public Result<List<AssessmentDetailVO>> getCompletedAssessments(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<AssessmentDetailVO> assessments = studentAssessmentService.getCompletedAssessments(userId);
            return Result.success(assessments);
        } catch (Exception e) {
            log.error("获取已完成测评列表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
}
