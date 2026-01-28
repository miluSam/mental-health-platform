package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.dto.ChatMessageVO;
import org.hst.mentalhealth.dto.ChatSendRequest;
import org.hst.mentalhealth.dto.ConversationVO;
import org.hst.mentalhealth.dto.CertificationDTO;
import org.hst.mentalhealth.entity.ChatMessage;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.ChatMessageMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.ChatService;
import org.hst.mentalhealth.service.CertificationService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {
    
    private final ChatMessageMapper chatMessageMapper;
    private final UserMapper userMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final CertificationService certificationService;
    
    @Override
    public ChatMessageVO sendMessage(Long senderId, ChatSendRequest request) {
        // 验证接收者存在
        User receiver = userMapper.selectById(request.getReceiverId());
        if (receiver == null) {
            throw new RuntimeException("接收者不存在");
        }
        
        // 保存消息
        ChatMessage message = new ChatMessage();
        message.setSenderId(senderId);
        message.setReceiverId(request.getReceiverId());
        message.setContent(request.getContent());
        message.setMessageType(request.getMessageType() != null ? request.getMessageType() : "TEXT");
        message.setIsRead(false);
        message.setCreatedTime(LocalDateTime.now());
        chatMessageMapper.insert(message);
        
        // 转换为VO - 对发送者来说是自己发的
        ChatMessageVO senderVO = toVO(message, senderId);
        
        // 转换为VO - 对接收者来说不是自己发的
        ChatMessageVO receiverVO = toVO(message, request.getReceiverId());
        
        // 通过WebSocket推送给接收者
        try {
            messagingTemplate.convertAndSendToUser(
                String.valueOf(request.getReceiverId()),
                "/queue/chat",
                receiverVO
            );
        } catch (Exception e) {
            // WebSocket发送失败不影响消息保存
            System.err.println("WebSocket send failed: " + e.getMessage());
        }
        
        return senderVO;
    }
    
    @Override
    public List<ConversationVO> getConversations(Long userId) {
        List<Long> partnerIds = chatMessageMapper.findConversationPartnerIds(userId);
        
        List<ConversationVO> conversations = new ArrayList<>();
        for (Long partnerId : partnerIds) {
            User partner = userMapper.selectById(partnerId);
            if (partner == null) continue;
            
            ChatMessage lastMessage = chatMessageMapper.findLastMessage(userId, partnerId);
            Integer unreadCount = chatMessageMapper.countUnreadFromPartner(userId, partnerId);
            
            ConversationVO vo = new ConversationVO();
            vo.setId(partnerId);
            vo.setName(partner.getRealName());
            vo.setUserType(partner.getUserType().name());
            vo.setLastMessage(lastMessage != null ? lastMessage.getContent() : "");
            vo.setLastTime(lastMessage != null ? lastMessage.getCreatedTime() : null);
            vo.setUnreadCount(unreadCount);
            
            // 获取教师的认证信息
            if (partner.getUserType() == User.UserType.TEACHER) {
                List<CertificationDTO.CertificationVO> certs = certificationService.getApprovedCertifications(partnerId);
                if (certs != null && !certs.isEmpty()) {
                    vo.setCertifications(certs.stream()
                        .map(CertificationDTO.CertificationVO::getCertificateName)
                        .collect(Collectors.toList()));
                }
            }
            
            conversations.add(vo);
        }
        
        // 按最后消息时间排序
        conversations.sort(Comparator.comparing(ConversationVO::getLastTime, 
            Comparator.nullsLast(Comparator.reverseOrder())));
        
        return conversations;
    }
    
    @Override
    public List<ChatMessageVO> getChatHistory(Long userId, Long partnerId, Integer page, Integer size) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
            .and(inner -> inner.eq(ChatMessage::getSenderId, userId).eq(ChatMessage::getReceiverId, partnerId))
            .or(inner -> inner.eq(ChatMessage::getSenderId, partnerId).eq(ChatMessage::getReceiverId, userId))
        );
        wrapper.orderByDesc(ChatMessage::getCreatedTime);
        
        // 简单分页
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);
        
        // 反转顺序，让最新的在最后
        List<ChatMessageVO> result = messages.stream()
            .map(m -> toVO(m, userId))
            .collect(Collectors.toList());
        java.util.Collections.reverse(result);
        
        return result;
    }
    
    @Override
    public void markAsRead(Long userId, Long partnerId) {
        LambdaUpdateWrapper<ChatMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ChatMessage::getSenderId, partnerId)
               .eq(ChatMessage::getReceiverId, userId)
               .eq(ChatMessage::getIsRead, false)
               .set(ChatMessage::getIsRead, true);
        chatMessageMapper.update(null, wrapper);
    }
    
    @Override
    public Integer getTotalUnreadCount(Long userId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getReceiverId, userId)
               .eq(ChatMessage::getIsRead, false);
        return Math.toIntExact(chatMessageMapper.selectCount(wrapper));
    }
    
    @Override
    public List<ConversationVO> searchChatableUsers(Long userId, String keyword) {
        // 获取当前用户
        User currentUser = userMapper.selectById(userId);
        if (currentUser == null) {
            return List.of();
        }
        
        // 根据用户类型决定搜索目标
        // 学生搜索教师，教师/管理员搜索学生
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(User::getId, userId) // 排除自己
               .eq(User::getStatus, User.UserStatus.ACTIVE);
        
        if (currentUser.getUserType() == User.UserType.STUDENT) {
            // 学生只能搜索教师
            wrapper.eq(User::getUserType, User.UserType.TEACHER);
        } else {
            // 教师/管理员可以搜索学生和其他教师
            wrapper.in(User::getUserType, User.UserType.STUDENT, User.UserType.TEACHER);
        }
        
        // 模糊搜索姓名或用户名
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                .like(User::getRealName, keyword)
                .or()
                .like(User::getUsername, keyword)
            );
        }
        
        wrapper.last("LIMIT 20"); // 限制结果数量
        
        List<User> users = userMapper.selectList(wrapper);
        
        return users.stream().map(user -> {
            ConversationVO vo = new ConversationVO();
            vo.setId(user.getId());
            vo.setName(user.getRealName());
            vo.setUserType(user.getUserType().name());
            vo.setLastMessage("");
            vo.setUnreadCount(0);
            
            // 获取教师的认证信息
            if (user.getUserType() == User.UserType.TEACHER) {
                List<CertificationDTO.CertificationVO> certs = certificationService.getApprovedCertifications(user.getId());
                if (certs != null && !certs.isEmpty()) {
                    vo.setCertifications(certs.stream()
                        .map(CertificationDTO.CertificationVO::getCertificateName)
                        .collect(Collectors.toList()));
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    private ChatMessageVO toVO(ChatMessage message, Long currentUserId) {
        ChatMessageVO vo = new ChatMessageVO();
        vo.setId(message.getId());
        vo.setSenderId(message.getSenderId());
        vo.setReceiverId(message.getReceiverId());
        vo.setContent(message.getContent());
        vo.setMessageType(message.getMessageType());
        vo.setIsRead(message.getIsRead());
        vo.setCreatedTime(message.getCreatedTime());
        vo.setIsMine(message.getSenderId().equals(currentUserId));
        
        // 获取发送者信息
        User sender = userMapper.selectById(message.getSenderId());
        if (sender != null) {
            vo.setSenderName(sender.getRealName());
        }
        
        // 获取接收者信息
        User receiver = userMapper.selectById(message.getReceiverId());
        if (receiver != null) {
            vo.setReceiverName(receiver.getRealName());
        }
        
        return vo;
    }
}
