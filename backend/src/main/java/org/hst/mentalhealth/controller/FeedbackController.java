package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.FeedbackRequest;
import org.hst.mentalhealth.dto.FeedbackVO;
import org.hst.mentalhealth.service.FeedbackService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户反馈控制器 - 用户接口
 */
@RestController
@RequestMapping("/user/feedback")
@RequiredArgsConstructor
public class FeedbackController {
    
    private final FeedbackService feedbackService;
    
    @PostMapping
    public Result<FeedbackVO> submitFeedback(Authentication authentication, @RequestBody FeedbackRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            FeedbackVO feedback = feedbackService.submitFeedback(userId, request);
            return Result.success(feedback);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/list")
    public Result<List<FeedbackVO>> getUserFeedbacks(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<FeedbackVO> feedbacks = feedbackService.getUserFeedbacks(userId);
            return Result.success(feedbacks);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteFeedback(Authentication authentication, @PathVariable Long id) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            feedbackService.deleteFeedback(userId, id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/scale/{scaleId}/evaluations")
    public Result<List<FeedbackVO>> getScaleEvaluations(@PathVariable Long scaleId) {
        try {
            List<FeedbackVO> evaluations = feedbackService.getScaleEvaluations(scaleId);
            return Result.success(evaluations);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/scale/{scaleId}/rating")
    public Result<Map<String, Double>> getScaleRating(@PathVariable Long scaleId) {
        try {
            Double rating = feedbackService.getScaleAverageRating(scaleId);
            return Result.success(Map.of("rating", rating));
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
