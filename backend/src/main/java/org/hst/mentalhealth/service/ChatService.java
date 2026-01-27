package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.ChatMessageVO;
import org.hst.mentalhealth.dto.ChatSendRequest;
import org.hst.mentalhealth.dto.ConversationVO;

import java.util.List;

public interface ChatService {
    
    /**
     * 发送消息
     */
    ChatMessageVO sendMessage(Long senderId, ChatSendRequest request);
    
    /**
     * 获取会话列表
     */
    List<ConversationVO> getConversations(Long userId);
    
    /**
     * 获取与某用户的聊天记录
     */
    List<ChatMessageVO> getChatHistory(Long userId, Long partnerId, Integer page, Integer size);
    
    /**
     * 标记消息为已读
     */
    void markAsRead(Long userId, Long partnerId);
    
    /**
     * 获取总未读消息数
     */
    Integer getTotalUnreadCount(Long userId);
    
    /**
     * 搜索可私聊的用户
     */
    List<ConversationVO> searchChatableUsers(Long userId, String keyword);
}
