package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.*;
import java.util.List;

/**
 * 教师学生管理服务接口
 */
public interface TeacherStudentService {
    
    /**
     * 获取学生列表（分页）
     */
    PageResult<TeacherStudentVO> getStudentList(Long teacherId, String keyword, String grade, 
            String className, String riskLevel, Integer page, Integer size);
    
    /**
     * 获取学生详情
     */
    TeacherStudentVO getStudentDetail(Long teacherId, Long studentId);
    
    /**
     * 获取学生测评历史
     */
    List<AssessmentHistoryVO> getStudentAssessments(Long teacherId, Long studentId);
    
    /**
     * 添加重点关注
     */
    void addFocusStudent(Long teacherId, FocusStudentRequest request);
    
    /**
     * 取消重点关注
     */
    void removeFocusStudent(Long teacherId, Long focusId);
    
    /**
     * 获取重点关注学生列表
     */
    List<FocusStudentVO> getFocusStudents(Long teacherId, String status);
    
    /**
     * 获取重点关注学生详情
     */
    FocusStudentVO getFocusStudentDetail(Long teacherId, Long focusId);
    
    /**
     * 添加跟进记录
     */
    void addFollowUpRecord(Long teacherId, FollowUpRequest request);
    
    /**
     * 更新干预状态
     */
    void updateInterventionStatus(Long teacherId, Long focusId, String status);
}
