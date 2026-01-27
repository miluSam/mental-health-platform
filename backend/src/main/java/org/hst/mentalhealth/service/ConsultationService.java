package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.*;
import java.util.List;

/**
 * 咨询预约服务接口
 */
public interface ConsultationService {
    
    // ==================== 学生端 ====================
    
    /**
     * 获取可预约的咨询师列表
     */
    List<CounselorVO> getAvailableCounselors();
    
    /**
     * 创建咨询预约
     */
    ConsultationVO createAppointment(Long studentUserId, ConsultationRequest request);
    
    /**
     * 取消预约
     */
    void cancelAppointment(Long userId, Long consultationId);
    
    /**
     * 获取学生的预约列表
     */
    List<ConsultationVO> getStudentAppointments(Long studentUserId, String status);
    
    /**
     * 获取预约详情
     */
    ConsultationVO getAppointmentDetail(Long userId, Long consultationId);
    
    /**
     * 提交满意度评价
     */
    void submitRating(Long userId, Long consultationId, Integer rating);
    
    // ==================== 教师端 ====================
    
    /**
     * 获取教师的预约列表
     */
    List<ConsultationVO> getTeacherAppointments(Long teacherUserId, String status);
    
    /**
     * 确认预约
     */
    void confirmAppointment(Long teacherUserId, Long consultationId);
    
    /**
     * 调整预约时间
     */
    void adjustAppointmentTime(Long teacherUserId, Long consultationId, java.time.LocalDateTime newTime);
    
    /**
     * 完成咨询并记录
     */
    void completeConsultation(Long teacherUserId, ConsultationRecordRequest request);
    
    /**
     * 获取教师咨询统计
     */
    ConsultationStatsVO getTeacherStats(Long teacherUserId);
}
