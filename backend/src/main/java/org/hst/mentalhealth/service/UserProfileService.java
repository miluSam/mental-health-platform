package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.*;

import java.util.List;

/**
 * 用户个人中心服务接口
 */
public interface UserProfileService {
    
    /**
     * 获取当前用户个人信息
     */
    UserProfileVO getProfile(Long userId);
    
    /**
     * 更新个人信息
     */
    void updateProfile(Long userId, UserProfileRequest request);
    
    /**
     * 修改密码
     */
    void changePassword(Long userId, ChangePasswordRequest request);
    
    /**
     * 获取测评历史
     */
    List<AssessmentHistoryVO> getAssessmentHistory(Long userId);
    
    /**
     * 获取干预记录
     */
    List<InterventionRecordVO> getInterventionRecords(Long userId);
}
