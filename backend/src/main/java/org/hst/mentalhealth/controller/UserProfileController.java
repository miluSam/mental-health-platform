package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.service.UserProfileService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 用户个人中心控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserProfileController {
    
    private final UserProfileService userProfileService;
    
    /**
     * 获取当前用户个人信息
     */
    @GetMapping("/profile")
    public Result<UserProfileVO> getProfile(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            UserProfileVO profile = userProfileService.getProfile(userId);
            return Result.success(profile);
        } catch (Exception e) {
            log.error("获取个人信息失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public Result<String> updateProfile(Authentication authentication,
                                        @RequestBody UserProfileRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            userProfileService.updateProfile(userId, request);
            return Result.success("个人信息更新成功");
        } catch (Exception e) {
            log.error("更新个人信息失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 修改密码
     */
    @PostMapping("/password")
    public Result<String> changePassword(Authentication authentication,
                                         @Valid @RequestBody ChangePasswordRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            userProfileService.changePassword(userId, request);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            log.error("修改密码失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取测评历史
     */
    @GetMapping("/assessments/history")
    public Result<List<AssessmentHistoryVO>> getAssessmentHistory(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<AssessmentHistoryVO> history = userProfileService.getAssessmentHistory(userId);
            return Result.success(history);
        } catch (Exception e) {
            log.error("获取测评历史失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取干预记录
     */
    @GetMapping("/interventions")
    public Result<List<InterventionRecordVO>> getInterventionRecords(Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            List<InterventionRecordVO> records = userProfileService.getInterventionRecords(userId);
            return Result.success(records);
        } catch (Exception e) {
            log.error("获取干预记录失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
}
