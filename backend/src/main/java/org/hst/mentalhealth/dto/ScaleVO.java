package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.Scale;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 量表视图对象
 */
@Data
public class ScaleVO {
    private Long id;
    private String name;
    private String code;
    private Scale.ScaleCategory category;
    private String description;
    private String instruction;
    private String applicablePopulation;
    private Integer estimatedTime;
    private Integer totalQuestions;
    private String scoringMethod;
    private String interpretationGuide;
    private String riskThresholds;
    private Boolean isActive;
    private Boolean isPublic;
    private Boolean isRecommended;
    private Long createdBy;
    private String creatorName;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    private List<DimensionVO> dimensions;
    private List<QuestionVO> questions;
    
    // 统计信息
    private Integer participantCount;
    private Double averageRating;
    
    @Data
    public static class DimensionVO {
        private Long id;
        private String name;
        private String code;
        private String description;
        private Double weight;
        private Integer sortOrder;
    }
    
    @Data
    public static class QuestionVO {
        private Long id;
        private Integer questionNo;
        private String content;
        private String questionType;
        private Long dimensionId;
        private String options;
        private String scoringRule;
        private Boolean isReverse;
        private Boolean isRequired;
    }
}
