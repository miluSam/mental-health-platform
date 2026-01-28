package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.MessageVO;
import java.util.List;

public interface MessageService {
    
    List<MessageVO> getUserMessages(Long userId);
    
    void markAsRead(Long userId, Long messageId);
    
    void markAllAsRead(Long userId);
    
    void deleteMessage(Long userId, Long messageId);
    
    int getUnreadCount(Long userId);
    
    void sendSystemMessage(Long receiverId, String title, String content);
    
    void sendSystemMessage(Long receiverId, String title, String content, String messageType);
    
    void sendAssessmentReminder(Long receiverId, String scaleName, Long assessmentId);
    
    void sendAssessmentReminder(Long receiverId, String scaleName, Long assessmentId, java.time.LocalDateTime deadline);
    
    void sendAssessmentReminder(Long receiverId, String scaleName, Long assessmentId, java.time.LocalDateTime deadline, Long taskId);
    
    void sendReportNotification(Long receiverId, String scaleName, Long reportId);
    
    void sendConsultationNotice(Long receiverId, String title, String content, Long consultationId);
    
    void sendInterventionGuidance(Long senderId, Long receiverId, String title, String content);
}
