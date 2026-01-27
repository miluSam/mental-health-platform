package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.service.ConsultationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生咨询预约控制器
 */
@Slf4j
@RestController
@RequestMapping("/student/consultation")
@RequiredArgsConstructor
public class StudentConsultationController {
    
    private final ConsultationService consultationService;
    
    /**
     * 获取可预约的咨询师列表
     */
    @GetMapping("/counselors")
    public Result<List<CounselorVO>> getCounselors() {
        try {
            List<CounselorVO> counselors = consultationService.getAvailableCounselors();
            return Result.success(counselors);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 创建咨询预约
     */
    @PostMapping("/create")
    public Result<ConsultationVO> createAppointment(
            Authentication authentication,
            @RequestBody ConsultationRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            ConsultationVO consultation = consultationService.createAppointment(userId, request);
            return Result.success(consultation);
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
     * 获取我的预约列表
     */
    @GetMapping("/list")
    public Result<List<ConsultationVO>> getMyAppointments(
            Authentication authentication,
            @RequestParam(required = false) String status) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<ConsultationVO> appointments = consultationService.getStudentAppointments(userId, status);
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
     * 提交满意度评价
     */
    @PostMapping("/{consultationId}/rate")
    public Result<String> submitRating(
            Authentication authentication,
            @PathVariable Long consultationId,
            @RequestParam Integer rating) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            consultationService.submitRating(userId, consultationId, rating);
            return Result.success("评价成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
