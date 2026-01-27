package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会话列表VO
 */
@Data
public class ConversationVO {
    private Long id; // 对方用户ID
    private String name; // 对方姓名
    private String avatar; // 对方头像
    private String userType; // 对方用户类型
    private String lastMessage; // 最后一条消息
    private LocalDateTime lastTime; // 最后消息时间
    private Integer unreadCount; // 未读消息数
}
