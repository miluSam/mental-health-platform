package org.hst.mentalhealth.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 重点关注学生VO
 */
@Data
public class FocusStudentVO {
    
    private Long id;
    private Long focusId;
    private Long userId;
    private String studentNo;
    private String name;
    private String gender;
    private String grade;
    private String major;
    private String className;
    private String phone;
    
    // 关注信息
    private String focusReason;
    private LocalDateTime focusDate;
    private String riskLevel;
    private String riskLevelText;
    private String interventionStatus;
    private String interventionStatusText;
    private String notes;
    
    // 最近测评
    private String latestScaleName;
    private LocalDateTime latestAssessmentTime;
    private BigDecimal latestScore;
    
    // 跟进记录
    private Integer followUpCount;
    private LocalDateTime lastFollowUpTime;
    private List<FollowUpRecord> followUpRecords;
    
    @Data
    public static class FollowUpRecord {
        private Long id;
        private String content;
        private LocalDateTime recordTime;
        private String recordBy;
    }
}
