package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.CreateUserRequest;
import org.hst.mentalhealth.dto.UserQueryRequest;
import org.hst.mentalhealth.dto.UserVO;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.service.AdminUserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员-用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminUserController {
    
    private final AdminUserService adminUserService;
    
    /**
     * 分页查询用户列表
     */
    @GetMapping
    public Result<PageResult<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) User.UserType userType,
            @RequestParam(required = false) User.UserStatus status,
            @RequestParam(required = false) String keyword) {
        try {
            UserQueryRequest request = new UserQueryRequest();
            request.setPage(page);
            request.setSize(size);
            request.setUserType(userType);
            request.setStatus(status);
            request.setKeyword(keyword);
            
            PageResult<UserVO> result = adminUserService.getUserList(request);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询用户列表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{userId}")
    public Result<UserVO> getUserDetail(@PathVariable Long userId) {
        try {
            UserVO user = adminUserService.getUserDetail(userId);
            return Result.success(user);
        } catch (Exception e) {
            log.error("获取用户详情失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    public Result<UserVO> createUser(@RequestBody CreateUserRequest request) {
        try {
            UserVO user = adminUserService.createUser(request);
            return Result.success(user);
        } catch (Exception e) {
            log.error("创建用户失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 重置用户密码
     */
    @PostMapping("/{userId}/reset-password")
    public Result<String> resetPassword(@PathVariable Long userId) {
        try {
            adminUserService.resetPassword(userId);
            return Result.success("密码重置成功，新密码为：123456");
        } catch (Exception e) {
            log.error("重置密码失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新用户状态
     */
    @PutMapping("/{userId}/status")
    public Result<String> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam User.UserStatus status) {
        try {
            adminUserService.updateUserStatus(userId, status);
            return Result.success("状态更新成功");
        } catch (Exception e) {
            log.error("更新用户状态失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 启用用户
     */
    @PostMapping("/{userId}/enable")
    public Result<String> enableUser(@PathVariable Long userId) {
        try {
            adminUserService.updateUserStatus(userId, User.UserStatus.ACTIVE);
            return Result.success("用户已启用");
        } catch (Exception e) {
            log.error("启用用户失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 禁用用户
     */
    @PostMapping("/{userId}/disable")
    public Result<String> disableUser(@PathVariable Long userId) {
        try {
            adminUserService.updateUserStatus(userId, User.UserStatus.LOCKED);
            return Result.success("用户已禁用");
        } catch (Exception e) {
            log.error("禁用用户失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 导出用户数据
     */
    @GetMapping("/export")
    public Result<List<UserVO>> exportUsers(
            @RequestParam(required = false) User.UserType userType,
            @RequestParam(required = false) User.UserStatus status,
            @RequestParam(required = false) String keyword) {
        try {
            UserQueryRequest request = new UserQueryRequest();
            request.setUserType(userType);
            request.setStatus(status);
            request.setKeyword(keyword);
            
            List<UserVO> users = adminUserService.exportUsers(request);
            return Result.success(users);
        } catch (Exception e) {
            log.error("导出用户数据失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 统计用户数量
     */
    @GetMapping("/count")
    public Result<Long> countUsers(@RequestParam(required = false) User.UserType userType) {
        try {
            Long count = adminUserService.countUsers(userType);
            return Result.success(count);
        } catch (Exception e) {
            log.error("统计用户数量失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    public Result<String> deleteUser(@PathVariable Long userId) {
        try {
            adminUserService.deleteUser(userId);
            return Result.success("用户删除成功");
        } catch (Exception e) {
            log.error("删除用户失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
