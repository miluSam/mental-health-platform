package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.service.MessageService;
import org.hst.mentalhealth.service.TeacherStudentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教师学生管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/teacher/students")
@RequiredArgsConstructor
public class TeacherStudentController {
    
    private final TeacherStudentService teacherStudentService;
    private final MessageService messageService;
    
    /**
     * 获取学生列表
     */
    @GetMapping("/list")
    public Result<PageResult<TeacherStudentVO>> getStudentList(
            Authentication authentication,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            PageResult<TeacherStudentVO> result = teacherStudentService.getStudentList(
                    teacherId, keyword, grade, className, riskLevel, page, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取学生详情
     */
    @GetMapping("/{studentId}")
    public Result<TeacherStudentVO> getStudentDetail(
            Authentication authentication,
            @PathVariable Long studentId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            TeacherStudentVO student = teacherStudentService.getStudentDetail(teacherId, studentId);
            return Result.success(student);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取学生测评历史
     */
    @GetMapping("/{studentId}/assessments")
    public Result<List<AssessmentHistoryVO>> getStudentAssessments(
            Authentication authentication,
            @PathVariable Long studentId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            List<AssessmentHistoryVO> assessments = teacherStudentService.getStudentAssessments(teacherId, studentId);
            return Result.success(assessments);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 添加重点关注
     */
    @PostMapping("/focus")
    public Result<String> addFocusStudent(
            Authentication authentication,
            @RequestBody FocusStudentRequest request) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherStudentService.addFocusStudent(teacherId, request);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 取消重点关注
     */
    @DeleteMapping("/focus/{focusId}")
    public Result<String> removeFocusStudent(
            Authentication authentication,
            @PathVariable Long focusId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherStudentService.removeFocusStudent(teacherId, focusId);
            return Result.success("取消成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取重点关注学生列表
     */
    @GetMapping("/focus/list")
    public Result<List<FocusStudentVO>> getFocusStudents(
            Authentication authentication,
            @RequestParam(required = false) String status) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            List<FocusStudentVO> students = teacherStudentService.getFocusStudents(teacherId, status);
            return Result.success(students);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取重点关注学生详情
     */
    @GetMapping("/focus/{focusId}")
    public Result<FocusStudentVO> getFocusStudentDetail(
            Authentication authentication,
            @PathVariable Long focusId) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            FocusStudentVO student = teacherStudentService.getFocusStudentDetail(teacherId, focusId);
            return Result.success(student);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 添加跟进记录
     */
    @PostMapping("/focus/follow-up")
    public Result<String> addFollowUpRecord(
            Authentication authentication,
            @RequestBody FollowUpRequest request) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherStudentService.addFollowUpRecord(teacherId, request);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 更新干预状态
     */
    @PutMapping("/focus/{focusId}/status")
    public Result<String> updateInterventionStatus(
            Authentication authentication,
            @PathVariable Long focusId,
            @RequestParam String status) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            teacherStudentService.updateInterventionStatus(teacherId, focusId, status);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 向学生发送消息
     */
    @PostMapping("/{studentId}/message")
    public Result<String> sendMessageToStudent(
            Authentication authentication,
            @PathVariable Long studentId,
            @RequestBody SendMessageRequest request) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            messageService.sendInterventionGuidance(teacherId, studentId, request.getTitle(), request.getContent());
            log.info("教师 {} 向学生 {} 发送消息: {}", teacherId, studentId, request.getTitle());
            return Result.success("发送成功");
        } catch (Exception e) {
            log.error("发送消息失败", e);
            return Result.error(500, e.getMessage(), null);
        }
    }
}
