package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.*;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 学生注册
     */
    void registerStudent(StudentRegisterRequest request);
    
    /**
     * 教师注册
     */
    void registerTeacher(TeacherRegisterRequest request);
    
    /**
     * 刷新token
     */
    LoginResponse refreshToken(String refreshToken);
    
    /**
     * 用户登出
     */
    void logout(String token);
}