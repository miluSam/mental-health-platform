package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.FeedbackVO;
import org.hst.mentalhealth.service.FeedbackService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 反馈管理控制器 - 管理员接口
 */
@RestController
@RequestMapping("/admin/feedback")
@RequiredArgsConstructor
public class FeedbackManageController {
    
    private final FeedbackService feedbackService;
    
    @GetMapping("/list")
    public Result<PageResult<FeedbackVO>> getAllFeedbacks(
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            PageResult<FeedbackVO> result = feedbackService.getAllFeedbacks(feedbackType, status, page, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/{id}")
    public Result<FeedbackVO> getFeedbackDetail(@PathVariable Long id) {
        try {
            FeedbackVO feedback = feedbackService.getFeedbackDetail(id);
            return Result.success(feedback);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/reply")
    public Result<Void> replyFeedback(Authentication authentication, @PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            Long adminId = Long.parseLong(authentication.getName());
            feedbackService.replyFeedback(adminId, id, body.get("reply"));
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/status")
    public Result<Void> updateStatus(Authentication authentication, @PathVariable Long id, @RequestParam String status) {
        try {
            Long adminId = Long.parseLong(authentication.getName());
            feedbackService.updateFeedbackStatus(adminId, id, status);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
