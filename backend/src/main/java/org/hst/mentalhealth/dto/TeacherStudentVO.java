package org.hst.mentalhealth.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教师查看学生VO
 */
@Data
public class TeacherStudentVO {
    
    private Long id;
    private Long userId;
    private String studentNo;
    private String name;
    private String gender;
    private String grade;
    private String major;
    private String college;
    private String className;
    private String phone;
    private String email;
    
    // 最近测评信息
    private String latestScaleName;
    private LocalDateTime latestAssessmentTime;
    private BigDecimal latestScore;
    private String riskLevel;
    private String riskLevelText;
    
    // 关注状态
    private Boolean isFocused;
    private Long focusId;
    private String focusReason;
    private LocalDateTime focusDate;
    
    // 统计信息
    private Integer totalAssessments;
    private Integer highRiskCount;
}
