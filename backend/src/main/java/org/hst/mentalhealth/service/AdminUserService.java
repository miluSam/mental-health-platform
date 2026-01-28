package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.CreateUserRequest;
import org.hst.mentalhealth.dto.UserQueryRequest;
import org.hst.mentalhealth.dto.UserVO;
import org.hst.mentalhealth.entity.User;

import java.util.List;

/**
 * 管理员用户管理服务接口
 */
public interface AdminUserService {
    
    /**
     * 分页查询用户列表
     */
    PageResult<UserVO> getUserList(UserQueryRequest request);
    
    /**
     * 获取用户详情
     */
    UserVO getUserDetail(Long userId);
    
    /**
     * 创建用户
     */
    UserVO createUser(CreateUserRequest request);
    
    /**
     * 重置用户密码
     */
    void resetPassword(Long userId);
    
    /**
     * 更新用户状态（启用/禁用）
     */
    void updateUserStatus(Long userId, User.UserStatus status);
    
    /**
     * 批量导出用户数据
     */
    List<UserVO> exportUsers(UserQueryRequest request);
    
    /**
     * 统计用户数量
     */
    Long countUsers(User.UserType userType);
    
    /**
     * 删除用户
     */
    void deleteUser(Long userId);
}
