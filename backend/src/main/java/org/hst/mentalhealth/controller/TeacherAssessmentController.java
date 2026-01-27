package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.service.TeacherAssessmentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教师测评管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/teacher/assessments")
@RequiredArgsConstructor
public class TeacherAssessmentController {
    
    private final TeacherAssessmentService teacherAssessmentService;
    
    /**
     * 获取待审核测评列表
     */
    @GetMapping("/pending")
    public Result<PageResult<AssessmentDetailVO>> getPendingAssessments(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            PageResult<AssessmentDetailVO> result = teacherAssessmentService.getPendingAssessments(teacherId, page, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 审核测评数据
     */
    @PostMapping("/{assessmentId}/validate")
    public Result<String> validateAssessment(
            Authentication authentication,
            @PathVariable Long assessmentId,
            @RequestParam Boolean isValid,
            @RequestParam(required = false) String reason) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherAssessmentService.validateAssessment(teacherId, assessmentId, isValid, reason);
            return Result.success("审核成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 创建团体测评任务
     */
    @PostMapping("/group-task")
    public Result<GroupTaskVO> createGroupTask(
            Authentication authentication,
            @RequestBody GroupTaskRequest request) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            GroupTaskVO task = teacherAssessmentService.createGroupTask(teacherId, request);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取团体测评任务列表
     */
    @GetMapping("/group-tasks")
    public Result<List<GroupTaskVO>> getGroupTasks(
            Authentication authentication,
            @RequestParam(required = false) String status) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            List<GroupTaskVO> tasks = teacherAssessmentService.getGroupTasks(teacherId, status);
            return Result.success(tasks);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取团体测评任务详情
     */
    @GetMapping("/group-task/{taskId}")
    public Result<GroupTaskVO> getGroupTaskDetail(
            Authentication authentication,
            @PathVariable Long taskId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            GroupTaskVO task = teacherAssessmentService.getGroupTaskDetail(teacherId, taskId);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 发布团体测评任务
     */
    @PostMapping("/group-task/{taskId}/publish")
    public Result<String> publishGroupTask(
            Authentication authentication,
            @PathVariable Long taskId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherAssessmentService.publishGroupTask(teacherId, taskId);
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 取消团体测评任务
     */
    @PostMapping("/group-task/{taskId}/cancel")
    public Result<String> cancelGroupTask(
            Authentication authentication,
            @PathVariable Long taskId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherAssessmentService.cancelGroupTask(teacherId, taskId);
            return Result.success("取消成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取任务完成进度
     */
    @GetMapping("/group-task/{taskId}/progress")
    public Result<GroupTaskVO> getTaskProgress(
            Authentication authentication,
            @PathVariable Long taskId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            GroupTaskVO task = teacherAssessmentService.getTaskProgress(teacherId, taskId);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取群体统计数据
     */
    @GetMapping("/stats")
    public Result<AssessmentStatsVO> getGroupStats(Authentication authentication) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            AssessmentStatsVO stats = teacherAssessmentService.getGroupStats(teacherId);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 创建干预方案
     */
    @PostMapping("/intervention-plan")
    public Result<String> createInterventionPlan(
            Authentication authentication,
            @RequestBody InterventionPlanRequest request) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherAssessmentService.createInterventionPlan(teacherId, request);
            return Result.success("创建成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
