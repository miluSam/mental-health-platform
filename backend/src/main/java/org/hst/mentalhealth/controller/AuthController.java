package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.service.AuthService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return Result.success("登录成功", response);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage());
            return Result.error(10001, e.getMessage(), null);
        }
    }
    
    /**
     * 学生注册
     */
    @PostMapping("/register/student")
    public Result<String> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        try {
            authService.registerStudent(request);
            return Result.success("注册成功");
        } catch (Exception e) {
            log.error("学生注册失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 教师注册
     */
    @PostMapping("/register/teacher")
    public Result<String> registerTeacher(@Valid @RequestBody TeacherRegisterRequest request) {
        try {
            authService.registerTeacher(request);
            return Result.success("注册成功");
        } catch (Exception e) {
            log.error("教师注册失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 刷新token
     */
    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            LoginResponse response = authService.refreshToken(request.getRefreshToken());
            return Result.success("刷新成功", response);
        } catch (Exception e) {
            log.error("刷新token失败: {}", e.getMessage());
            return Result.error(10004, e.getMessage(), null);
        }
    }
    
    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        try {
            String token = extractTokenFromRequest(request);
            if (token != null) {
                authService.logout(token);
            }
            return Result.success("登出成功");
        } catch (Exception e) {
            log.error("登出失败: {}", e.getMessage());
            return Result.success("登出成功"); // 即使失败也返回成功，避免前端报错
        }
    }
    
    /**
     * 从请求中提取token
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    
    /**
     * 刷新token请求DTO
     */
    public static class RefreshTokenRequest {
        private String refreshToken;
        
        public String getRefreshToken() {
            return refreshToken;
        }
        
        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }
}