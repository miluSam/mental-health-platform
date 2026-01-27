package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.*;

import java.util.List;

/**
 * 学生测评服务接口
 */
public interface StudentAssessmentService {
    
    /**
     * 获取可用量表列表
     */
    List<ScaleDetailVO> getAvailableScales();
    
    /**
     * 获取量表详情
     */
    ScaleDetailVO getScaleDetail(Long scaleId);
    
    /**
     * 开始测评
     */
    AssessmentDetailVO startAssessment(Long userId, Long scaleId);
    
    /**
     * 获取测评详情（包含题目和已保存答案，用于断点续答）
     */
    AssessmentDetailVO getAssessmentDetail(Long userId, Long assessmentId);
    
    /**
     * 保存答案（支持断点续答）
     */
    void saveAnswers(Long userId, SubmitAnswerRequest request);
    
    /**
     * 提交测评
     */
    AssessmentDetailVO submitAssessment(Long userId, Long assessmentId);
    
    /**
     * 获取进行中的测评列表
     */
    List<AssessmentDetailVO> getInProgressAssessments(Long userId);
    
    /**
     * 获取已完成的测评列表
     */
    List<AssessmentDetailVO> getCompletedAssessments(Long userId);
}
