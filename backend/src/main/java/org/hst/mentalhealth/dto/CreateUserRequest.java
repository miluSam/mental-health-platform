package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 创建用户请求
 */
@Data
public class CreateUserRequest {
    private String username;
    private String password;
    private String realName;
    private String userType;
    private String phone;
    private String email;
    
    // 学生信息
    private String studentNo;
    private String grade;
    private String college;
    private String major;
    private String className;
    
    // 教师信息
    private String teacherNo;
    private String title;
    private String department;
    private Boolean isCounselor;
}