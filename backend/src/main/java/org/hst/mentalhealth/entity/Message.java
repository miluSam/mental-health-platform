package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统消息实体类
 */
@Data
@TableName("messages")
public class Message {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long senderId;
    
    private Long receiverId;
    
    private MessageType messageType;
    
    private String title;
    
    private String content;
    
    private Boolean isRead;
    
    private LocalDateTime readTime;
    
    private Long relatedId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    public enum MessageType {
        SYSTEM, ASSESSMENT_REMINDER, REPORT_GENERATED, CONSULTATION_NOTICE, INTERVENTION_GUIDANCE
    }
}
