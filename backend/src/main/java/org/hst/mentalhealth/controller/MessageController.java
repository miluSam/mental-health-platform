package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.MessageVO;
import org.hst.mentalhealth.service.MessageService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    
    private final MessageService messageService;
    
    @GetMapping
    public Result<List<MessageVO>> getMessages(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<MessageVO> messages = messageService.getUserMessages(userId);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadCount(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            int count = messageService.getUnreadCount(userId);
            return Result.success(Map.of("count", count));
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            messageService.markAsRead(userId, id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            messageService.markAllAsRead(userId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            messageService.deleteMessage(userId, id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
