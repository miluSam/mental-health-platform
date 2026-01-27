package org.hst.mentalhealth.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 测评报告VO
 */
@Data
public class ReportVO {
    
    private Long id;
    
    private Long assessmentId;
    
    private Long scaleId;
    
    private String scaleName;
    
    private String scaleCategory;
    
    private LocalDateTime completeTime;
    
    private LocalDateTime generatedTime;
    
    private BigDecimal totalScore;
    
    private String riskLevel;
    
    private String riskLevelText;
    
    private String overallEvaluation;
    
    private String riskAnalysis;
    
    private String suggestions;
    
    private List<DimensionScoreVO> dimensionScores;
    
    private List<ResourceVO> resources;
    
    private Boolean hasIntervention;
    
    /**
     * 维度得分
     */
    @Data
    public static class DimensionScoreVO {
        private Long dimensionId;
        private String dimensionName;
        private String description;
        private Integer score;
        private Integer minScore;
        private Integer maxScore;
        private String level;
        private String levelText;
        private Double percentage;
    }
    
    /**
     * 资源推荐
     */
    @Data
    public static class ResourceVO {
        private String title;
        private String type;
        private String url;
        private String description;
    }
}
