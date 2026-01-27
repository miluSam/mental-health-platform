package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 用户个人信息更新请求DTO
 */
@Data
public class UserProfileRequest {
    
    private String realName;
    
    private String email;
    
    private String phone;
    
    private String gender;
    
    // 学生特有字段
    private String studentNo;
    
    private String grade;
    
    private String major;
    
    private String college;
    
    private String className;
    
    private String emergencyContact;
    
    private String emergencyPhone;
    
    private String emergencyRelation;
    
    // 教师特有字段
    private String teacherNo;
    
    private String title;
    
    private String department;
    
    private String specialization;
    
    private String consultationAreas;
}
