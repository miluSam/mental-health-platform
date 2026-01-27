package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.User;

import java.time.LocalDateTime;

/**
 * 用户个人信息VO
 */
@Data
public class UserProfileVO {
    
    private Long id;
    
    private String username;
    
    private String realName;
    
    private User.UserType userType;
    
    private String email;
    
    private String phone;
    
    private String gender;
    
    private LocalDateTime lastLoginTime;
    
    private LocalDateTime createdTime;
    
    // 学生特有信息
    private StudentProfile studentInfo;
    
    // 教师特有信息
    private TeacherProfile teacherInfo;
    
    @Data
    public static class StudentProfile {
        private String studentNo;
        private String gender;
        private String grade;
        private String major;
        private String college;
        private String className;
        private String emergencyContact;
        private String emergencyPhone;
        private String emergencyRelation;
    }
    
    @Data
    public static class TeacherProfile {
        private String teacherNo;
        private String title;
        private String department;
        private String specialization;
        private String consultationAreas;
        private Boolean isCounselor;
    }
}
