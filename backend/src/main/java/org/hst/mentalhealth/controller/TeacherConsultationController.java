package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.service.ConsultationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 教师咨询管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/teacher/consultation")
@RequiredArgsConstructor
public class TeacherConsultationController {
    
    private final ConsultationService consultationService;
    
    /**
     * 获取我的预约列表
     */
    @GetMapping("/list")
    public Result<List<ConsultationVO>> getMyAppointments(
            Authentication authentication,
            @RequestParam(required = false) String status) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<ConsultationVO> appointments = consultationService.getTeacherAppointments(userId, status);
            return Result.success(appointments);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取预约详情
     */
    @GetMapping("/{consultationId}")
    public Result<ConsultationVO> getAppointmentDetail(
            Authentication authentication,
            @PathVariable Long consultationId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            ConsultationVO consultation = consultationService.getAppointmentDetail(userId, consultationId);
            return Result.success(consultation);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 确认预约
     */
    @PostMapping("/{consultationId}/confirm")
    public Result<String> confirmAppointment(
            Authentication authentication,
            @PathVariable Long consultationId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            consultationService.confirmAppointment(userId, consultationId);
            return Result.success("确认成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 调整预约时间
     */
    @PostMapping("/{consultationId}/adjust-time")
    public Result<String> adjustAppointmentTime(
            Authentication authentication,
            @PathVariable Long consultationId,
            @RequestParam String newTime) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            LocalDateTime time = LocalDateTime.parse(newTime);
            consultationService.adjustAppointmentTime(userId, consultationId, time);
            return Result.success("调整成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 取消预约
     */
    @PostMapping("/{consultationId}/cancel")
    public Result<String> cancelAppointment(
            Authentication authentication,
            @PathVariable Long consultationId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            consultationService.cancelAppointment(userId, consultationId);
            return Result.success("取消成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 完成咨询并记录
     */
    @PostMapping("/complete")
    public Result<String> completeConsultation(
            Authentication authentication,
            @RequestBody ConsultationRecordRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            consultationService.completeConsultation(userId, request);
            return Result.success("记录成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取咨询统计
     */
    @GetMapping("/stats")
    public Result<ConsultationStatsVO> getStats(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            ConsultationStatsVO stats = consultationService.getTeacherStats(userId);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
