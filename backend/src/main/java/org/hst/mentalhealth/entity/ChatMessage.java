package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天消息实体
 */
@Data
@TableName("chat_messages")
public class ChatMessage {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 发送者ID */
    private Long senderId;
    
    /** 接收者ID */
    private Long receiverId;
    
    /** 消息内容 */
    private String content;
    
    /** 消息类型: TEXT, IMAGE, FILE */
    private String messageType;
    
    /** 是否已读 */
    private Boolean isRead;
    
    /** 发送时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
