package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.ChatMessageVO;
import org.hst.mentalhealth.dto.ChatSendRequest;
import org.hst.mentalhealth.dto.ConversationVO;
import org.hst.mentalhealth.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * 聊天控制器
 */
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {
    
    private final ChatService chatService;
    
    /**
     * 获取会话列表
     */
    @GetMapping("/conversations")
    public Result<List<ConversationVO>> getConversations(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<ConversationVO> conversations = chatService.getConversations(userId);
            return Result.success(conversations);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取聊天记录
     */
    @GetMapping("/history/{partnerId}")
    public Result<List<ChatMessageVO>> getChatHistory(
            Authentication authentication,
            @PathVariable Long partnerId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer size) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<ChatMessageVO> messages = chatService.getChatHistory(userId, partnerId, page, size);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 发送消息（HTTP方式，备用）
     */
    @PostMapping("/send")
    public Result<ChatMessageVO> sendMessage(Authentication authentication, @RequestBody ChatSendRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            ChatMessageVO message = chatService.sendMessage(userId, request);
            return Result.success(message);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 标记消息为已读
     */
    @PostMapping("/read/{partnerId}")
    public Result<?> markAsRead(Authentication authentication, @PathVariable Long partnerId) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            chatService.markAsRead(userId, partnerId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取未读消息数
     */
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadCount(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            Integer count = chatService.getTotalUnreadCount(userId);
            return Result.success(Map.of("count", count));
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 搜索可私聊的用户（学生搜索教师，教师搜索学生）
     */
    @GetMapping("/search-users")
    public Result<?> searchUsers(Authentication authentication, @RequestParam String keyword) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            return Result.success(chatService.searchChatableUsers(userId, keyword));
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * WebSocket消息处理
     */
    @MessageMapping("/chat.send")
    public void handleChatMessage(@Payload ChatSendRequest request, Principal principal) {
        Long senderId = Long.parseLong(principal.getName());
        chatService.sendMessage(senderId, request);
    }
}
