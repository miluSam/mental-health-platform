package org.hst.mentalhealth.dto;

import lombok.Data;

import java.util.List;

/**
 * 量表详情VO（学生端）
 */
@Data
public class ScaleDetailVO {
    
    private Long id;
    
    private String name;
    
    private String description;
    
    private String category;
    
    private Integer questionCount;
    
    private Integer estimatedMinutes;
    
    private String instructions;
    
    private String resultExplanation;
    
    private Boolean isPublic;
    
    private Boolean isActive;
    
    // 量表维度
    private List<DimensionVO> dimensions;
    
    @Data
    public static class DimensionVO {
        private Long id;
        private String name;
        private String description;
        private Integer minScore;
        private Integer maxScore;
    }
}
