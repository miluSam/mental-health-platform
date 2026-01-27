package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.*;
import java.util.List;

/**
 * 教师测评管理服务接口
 */
public interface TeacherAssessmentService {
    
    /**
     * 获取学生测评数据列表（待审核）
     */
    PageResult<AssessmentDetailVO> getPendingAssessments(Long teacherId, Integer page, Integer size);
    
    /**
     * 审核测评数据有效性
     */
    void validateAssessment(Long teacherId, Long assessmentId, Boolean isValid, String reason);
    
    /**
     * 创建团体测评任务
     */
    GroupTaskVO createGroupTask(Long teacherId, GroupTaskRequest request);
    
    /**
     * 获取团体测评任务列表
     */
    List<GroupTaskVO> getGroupTasks(Long teacherId, String status);
    
    /**
     * 获取团体测评任务详情
     */
    GroupTaskVO getGroupTaskDetail(Long teacherId, Long taskId);
    
    /**
     * 发布团体测评任务
     */
    void publishGroupTask(Long teacherId, Long taskId);
    
    /**
     * 取消团体测评任务
     */
    void cancelGroupTask(Long teacherId, Long taskId);
    
    /**
     * 获取任务完成情况
     */
    GroupTaskVO getTaskProgress(Long teacherId, Long taskId);
    
    /**
     * 获取群体统计数据
     */
    AssessmentStatsVO getGroupStats(Long teacherId);
    
    /**
     * 生成干预方案
     */
    void createInterventionPlan(Long teacherId, InterventionPlanRequest request);
}
