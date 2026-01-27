package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.Assessment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 测评详情VO
 */
@Data
public class AssessmentDetailVO {
    
    private Long id;
    
    private Long scaleId;
    
    private String scaleName;
    
    private String scaleDescription;
    
    private Assessment.AssessmentStatus status;
    
    private String statusText;
    
    private LocalDateTime startTime;
    
    private LocalDateTime completeTime;
    
    private BigDecimal totalScore;
    
    private Assessment.RiskLevel riskLevel;
    
    private String riskLevelText;
    
    // 总题目数
    private Integer totalQuestions;
    
    // 已答题数
    private Integer answeredQuestions;
    
    // 进度百分比
    private Double progress;
    
    // 题目列表（用于继续答题）
    private List<QuestionVO> questions;
    
    // 已保存的答案
    private List<AnswerVO> savedAnswers;
    
    @Data
    public static class QuestionVO {
        private Long id;
        private Integer orderNum;
        private String content;
        private String questionType;
        private String options;
        private Long dimensionId;
        private String dimensionName;
    }
    
    @Data
    public static class AnswerVO {
        private Long questionId;
        private String answer;
        private Integer score;
    }
}
