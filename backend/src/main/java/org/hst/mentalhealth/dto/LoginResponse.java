package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse {
    
    private String token;
    
    private String refreshToken;
    
    private UserInfo userInfo;
    
    private Long expiresIn;
    
    @Data
    public static class UserInfo {
        private Long id;
        private String username;
        private String realName;
        private User.UserType userType;
        private String email;
        private String phone;
        private List<String> permissions;
        private LocalDateTime lastLoginTime;
        
        // 学生特有信息
        private StudentInfo studentInfo;
        
        // 教师特有信息
        private TeacherInfo teacherInfo;
    }
    
    @Data
    public static class StudentInfo {
        private String studentNo;
        private String grade;
        private String major;
        private String college;
        private String className;
        private String emergencyContact;
        private String emergencyPhone;
    }
    
    @Data
    public static class TeacherInfo {
        private String teacherNo;
        private String title;
        private String department;
        private String specialization;
        private String consultationAreas;
        private Boolean isCounselor;
    }
}