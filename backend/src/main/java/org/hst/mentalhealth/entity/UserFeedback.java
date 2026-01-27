package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户反馈实体类
 */
@Data
@TableName("user_feedback")
public class UserFeedback {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private FeedbackType feedbackType;
    
    private Long relatedId;
    
    private String title;
    
    private String content;
    
    private Integer rating;
    
    private FeedbackStatus status;
    
    private String adminReply;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum FeedbackType {
        SCALE_EVALUATION, SYSTEM_BUG, FEATURE_REQUEST, GENERAL
    }
    
    public enum FeedbackStatus {
        PENDING, PROCESSING, RESOLVED, CLOSED
    }
}
