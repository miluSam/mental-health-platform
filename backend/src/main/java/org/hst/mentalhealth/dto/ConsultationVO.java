package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 咨询预约VO
 */
@Data
public class ConsultationVO {
    
    private Long id;
    
    // 学生信息
    private Long studentId;
    private Long studentUserId;
    private String studentNo;
    private String studentName;
    private String studentGrade;
    private String studentClassName;
    private String studentPhone;
    
    // 教师信息
    private Long teacherId;
    private Long teacherUserId;
    private String teacherName;
    private String teacherTitle;
    private String teacherDepartment;
    private String teacherSpecialization;
    
    // 预约信息
    private LocalDateTime appointmentTime;
    private String consultationType;
    private String consultationTypeText;
    private String status;
    private String statusText;
    private String studentDescription;
    private String teacherNotes;
    private String consultationRecord;
    private String interventionPlan;
    private Integer satisfactionRating;
    
    // 关联测评
    private Long assessmentId;
    private String assessmentScaleName;
    private String assessmentRiskLevel;
    
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
