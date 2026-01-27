package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.FeedbackRequest;
import org.hst.mentalhealth.dto.FeedbackVO;
import java.util.List;

public interface FeedbackService {
    
    // 用户接口
    FeedbackVO submitFeedback(Long userId, FeedbackRequest request);
    
    List<FeedbackVO> getUserFeedbacks(Long userId);
    
    void deleteFeedback(Long userId, Long feedbackId);
    
    // 管理接口
    PageResult<FeedbackVO> getAllFeedbacks(String feedbackType, String status, Integer page, Integer size);
    
    FeedbackVO getFeedbackDetail(Long id);
    
    void replyFeedback(Long adminId, Long feedbackId, String reply);
    
    void updateFeedbackStatus(Long adminId, Long feedbackId, String status);
    
    // 量表评价
    List<FeedbackVO> getScaleEvaluations(Long scaleId);
    
    Double getScaleAverageRating(Long scaleId);
}
