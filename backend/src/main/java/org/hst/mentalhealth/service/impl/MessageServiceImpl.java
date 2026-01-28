package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.dto.MessageVO;
import org.hst.mentalhealth.entity.Message;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.MessageMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.MessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {
    
    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    @Override
    public List<MessageVO> getUserMessages(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
               .orderByDesc(Message::getCreatedTime);
        
        List<Message> messages = messageMapper.selectList(wrapper);
        return messages.stream().map(this::toVO).collect(Collectors.toList());
    }
    
    @Override
    public void markAsRead(Long userId, Long messageId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getId, messageId)
               .eq(Message::getReceiverId, userId)
               .set(Message::getIsRead, true)
               .set(Message::getReadTime, LocalDateTime.now());
        messageMapper.update(null, wrapper);
    }
    
    @Override
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
               .eq(Message::getIsRead, false)
               .set(Message::getIsRead, true)
               .set(Message::getReadTime, LocalDateTime.now());
        messageMapper.update(null, wrapper);
    }
    
    @Override
    public void deleteMessage(Long userId, Long messageId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getId, messageId)
               .eq(Message::getReceiverId, userId);
        messageMapper.delete(wrapper);
    }
    
    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
               .eq(Message::getIsRead, false);
        return Math.toIntExact(messageMapper.selectCount(wrapper));
    }
    
    @Override
    public void sendSystemMessage(Long receiverId, String title, String content) {
        sendSystemMessage(receiverId, title, content, "SYSTEM");
    }
    
    @Override
    public void sendSystemMessage(Long receiverId, String title, String content, String messageType) {
        sendSystemMessage(receiverId, title, content, messageType, null);
    }
    
    public void sendSystemMessage(Long receiverId, String title, String content, String messageType, Long relatedId) {
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setMessageType(Message.MessageType.valueOf(messageType.equals("ASSESSMENT") ? "ASSESSMENT_REMINDER" : messageType));
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(relatedId);
        message.setIsRead(false);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
    }
    
    @Override
    public void sendAssessmentReminder(Long receiverId, String scaleName, Long assessmentId) {
        sendAssessmentReminder(receiverId, scaleName, assessmentId, null, null);
    }
    
    @Override
    public void sendAssessmentReminder(Long receiverId, String scaleName, Long assessmentId, LocalDateTime deadline) {
        sendAssessmentReminder(receiverId, scaleName, assessmentId, deadline, null);
    }
    
    @Override
    public void sendAssessmentReminder(Long receiverId, String scaleName, Long assessmentId, LocalDateTime deadline, Long taskId) {
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setMessageType(Message.MessageType.ASSESSMENT_REMINDER);
        message.setTitle("测评提醒");
        String content = "您有一个待完成的测评：" + scaleName;
        if (deadline != null) {
            content += "，截止时间：" + deadline.toString().replace("T", " ").substring(0, 16);
            // 在内容末尾添加机器可读的截止时间标记
            content += " [DEADLINE:" + deadline.toString() + "]";
        }
        if (taskId != null) {
            // 添加任务ID标记，用于检查任务是否被取消
            content += " [TASKID:" + taskId + "]";
        }
        content += "，请及时完成。";
        message.setContent(content);
        message.setRelatedId(assessmentId);
        message.setIsRead(false);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
    }
    
    @Override
    public void sendReportNotification(Long receiverId, String scaleName, Long reportId) {
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setMessageType(Message.MessageType.REPORT_GENERATED);
        message.setTitle("报告生成通知");
        message.setContent("您的" + scaleName + "测评报告已生成，请查看。");
        message.setRelatedId(reportId);
        message.setIsRead(false);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
    }
    
    @Override
    public void sendConsultationNotice(Long receiverId, String title, String content, Long consultationId) {
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setMessageType(Message.MessageType.CONSULTATION_NOTICE);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(consultationId);
        message.setIsRead(false);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
    }
    
    @Override
    public void sendInterventionGuidance(Long senderId, Long receiverId, String title, String content) {
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setMessageType(Message.MessageType.INTERVENTION_GUIDANCE);
        message.setTitle(title);
        message.setContent(content);
        message.setIsRead(false);
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);
    }
    
    private MessageVO toVO(Message message) {
        MessageVO vo = new MessageVO();
        vo.setId(message.getId());
        vo.setType(convertType(message.getMessageType()));
        vo.setTitle(message.getTitle());
        vo.setContent(message.getContent());
        vo.setTime(message.getCreatedTime() != null ? message.getCreatedTime().format(FORMATTER) : "");
        vo.setIsRead(message.getIsRead());
        vo.setRelatedId(message.getRelatedId());
        
        if (message.getSenderId() != null) {
            User sender = userMapper.selectById(message.getSenderId());
            if (sender != null) {
                vo.setSenderName(sender.getRealName());
            }
        }
        return vo;
    }
    
    private String convertType(Message.MessageType type) {
        if (type == null) return "system";
        return switch (type) {
            case SYSTEM -> "system";
            case ASSESSMENT_REMINDER -> "assessment";
            case REPORT_GENERATED -> "report";
            case CONSULTATION_NOTICE -> "appointment";
            case INTERVENTION_GUIDANCE -> "intervention";
        };
    }
}
