package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.FeedbackRequest;
import org.hst.mentalhealth.dto.FeedbackVO;
import org.hst.mentalhealth.entity.Scale;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.entity.UserFeedback;
import org.hst.mentalhealth.mapper.ScaleMapper;
import org.hst.mentalhealth.mapper.UserFeedbackMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.FeedbackService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {
    
    private final UserFeedbackMapper feedbackMapper;
    private final UserMapper userMapper;
    private final ScaleMapper scaleMapper;
    
    @Override
    public FeedbackVO submitFeedback(Long userId, FeedbackRequest request) {
        UserFeedback feedback = new UserFeedback();
        feedback.setUserId(userId);
        feedback.setFeedbackType(parseFeedbackType(request.getFeedbackType()));
        feedback.setRelatedId(request.getRelatedId());
        feedback.setTitle(request.getTitle());
        feedback.setContent(request.getContent());
        feedback.setRating(request.getRating());
        feedback.setStatus(UserFeedback.FeedbackStatus.PENDING);
        feedback.setCreatedTime(LocalDateTime.now());
        feedback.setUpdatedTime(LocalDateTime.now());
        
        feedbackMapper.insert(feedback);
        return toVO(feedback);
    }
    
    @Override
    public List<FeedbackVO> getUserFeedbacks(Long userId) {
        LambdaQueryWrapper<UserFeedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFeedback::getUserId, userId)
               .orderByDesc(UserFeedback::getCreatedTime);
        
        List<UserFeedback> feedbacks = feedbackMapper.selectList(wrapper);
        return feedbacks.stream().map(this::toVO).collect(Collectors.toList());
    }
    
    @Override
    public void deleteFeedback(Long userId, Long feedbackId) {
        LambdaQueryWrapper<UserFeedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFeedback::getId, feedbackId)
               .eq(UserFeedback::getUserId, userId);
        feedbackMapper.delete(wrapper);
    }
    
    @Override
    public PageResult<FeedbackVO> getAllFeedbacks(String feedbackType, String status, Integer page, Integer size) {
        LambdaQueryWrapper<UserFeedback> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(feedbackType)) {
            wrapper.eq(UserFeedback::getFeedbackType, parseFeedbackType(feedbackType));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(UserFeedback::getStatus, parseStatus(status));
        }
        wrapper.orderByDesc(UserFeedback::getCreatedTime);
        
        Page<UserFeedback> pageParam = new Page<>(page, size);
        Page<UserFeedback> result = feedbackMapper.selectPage(pageParam, wrapper);
        
        List<FeedbackVO> voList = result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(result, voList);
    }
    
    @Override
    public FeedbackVO getFeedbackDetail(Long id) {
        UserFeedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new RuntimeException("反馈不存在");
        }
        return toVO(feedback);
    }
    
    @Override
    public void replyFeedback(Long adminId, Long feedbackId, String reply) {
        UserFeedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) {
            throw new RuntimeException("反馈不存在");
        }
        
        feedback.setAdminReply(reply);
        feedback.setStatus(UserFeedback.FeedbackStatus.RESOLVED);
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);
    }
    
    @Override
    public void updateFeedbackStatus(Long adminId, Long feedbackId, String status) {
        UserFeedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) {
            throw new RuntimeException("反馈不存在");
        }
        
        feedback.setStatus(parseStatus(status));
        feedback.setUpdatedTime(LocalDateTime.now());
        feedbackMapper.updateById(feedback);
    }
    
    @Override
    public List<FeedbackVO> getScaleEvaluations(Long scaleId) {
        LambdaQueryWrapper<UserFeedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFeedback::getFeedbackType, UserFeedback.FeedbackType.SCALE_EVALUATION)
               .eq(UserFeedback::getRelatedId, scaleId)
               .orderByDesc(UserFeedback::getCreatedTime);
        
        List<UserFeedback> feedbacks = feedbackMapper.selectList(wrapper);
        return feedbacks.stream().map(this::toVO).collect(Collectors.toList());
    }
    
    @Override
    public Double getScaleAverageRating(Long scaleId) {
        LambdaQueryWrapper<UserFeedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFeedback::getFeedbackType, UserFeedback.FeedbackType.SCALE_EVALUATION)
               .eq(UserFeedback::getRelatedId, scaleId)
               .isNotNull(UserFeedback::getRating);
        
        List<UserFeedback> feedbacks = feedbackMapper.selectList(wrapper);
        if (feedbacks.isEmpty()) {
            return 0.0;
        }
        
        double sum = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToInt(UserFeedback::getRating)
                .sum();
        return sum / feedbacks.size();
    }
    
    private FeedbackVO toVO(UserFeedback feedback) {
        FeedbackVO vo = new FeedbackVO();
        vo.setId(feedback.getId());
        vo.setUserId(feedback.getUserId());
        vo.setFeedbackType(feedback.getFeedbackType() != null ? feedback.getFeedbackType().name() : null);
        vo.setFeedbackTypeText(getFeedbackTypeText(feedback.getFeedbackType()));
        vo.setRelatedId(feedback.getRelatedId());
        vo.setTitle(feedback.getTitle());
        vo.setContent(feedback.getContent());
        vo.setRating(feedback.getRating());
        vo.setStatus(feedback.getStatus() != null ? feedback.getStatus().name() : null);
        vo.setStatusText(getStatusText(feedback.getStatus()));
        vo.setAdminReply(feedback.getAdminReply());
        vo.setCreatedTime(feedback.getCreatedTime());
        vo.setUpdatedTime(feedback.getUpdatedTime());
        
        if (feedback.getUserId() != null) {
            User user = userMapper.selectById(feedback.getUserId());
            if (user != null) {
                vo.setUserName(user.getRealName());
            }
        }
        
        if (feedback.getFeedbackType() == UserFeedback.FeedbackType.SCALE_EVALUATION && feedback.getRelatedId() != null) {
            Scale scale = scaleMapper.selectById(feedback.getRelatedId());
            if (scale != null) {
                vo.setRelatedName(scale.getName());
            }
        }
        
        return vo;
    }
    
    private String getFeedbackTypeText(UserFeedback.FeedbackType type) {
        if (type == null) return "未知";
        return switch (type) {
            case SCALE_EVALUATION -> "量表评价";
            case SYSTEM_BUG -> "系统问题";
            case FEATURE_REQUEST -> "功能建议";
            case GENERAL -> "一般反馈";
        };
    }
    
    private String getStatusText(UserFeedback.FeedbackStatus status) {
        if (status == null) return "未知";
        return switch (status) {
            case PENDING -> "待处理";
            case PROCESSING -> "处理中";
            case RESOLVED -> "已解决";
            case CLOSED -> "已关闭";
        };
    }
    
    private UserFeedback.FeedbackType parseFeedbackType(String type) {
        if (type == null) return UserFeedback.FeedbackType.GENERAL;
        try {
            return UserFeedback.FeedbackType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            return UserFeedback.FeedbackType.GENERAL;
        }
    }
    
    private UserFeedback.FeedbackStatus parseStatus(String status) {
        if (status == null) return UserFeedback.FeedbackStatus.PENDING;
        try {
            return UserFeedback.FeedbackStatus.valueOf(status.toUpperCase());
        } catch (Exception e) {
            return UserFeedback.FeedbackStatus.PENDING;
        }
    }
}
