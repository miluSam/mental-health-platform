package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.Scale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 量表请求DTO
 */
@Data
public class ScaleRequest {
    
    private Long id;
    
    @NotBlank(message = "量表名称不能为空")
    private String name;
    
    @NotBlank(message = "量表编码不能为空")
    private String code;
    
    @NotNull(message = "量表分类不能为空")
    private Scale.ScaleCategory category;
    
    private String description;
    private String instruction;
    private String applicablePopulation;
    private Integer estimatedTime;
    private String scoringMethod;
    private String interpretationGuide;
    private String riskThresholds;
    private Boolean isActive = true;
    private Boolean isPublic = true;
    
    private List<DimensionRequest> dimensions;
    private List<QuestionRequest> questions;
    
    @Data
    public static class DimensionRequest {
        private Long id;
        private String name;
        private String code;
        private String description;
        private Double weight = 1.0;
        private Integer sortOrder;
    }
    
    @Data
    public static class QuestionRequest {
        private Long id;
        private Integer questionNo;
        private String content;
        private String questionType;
        private String dimensionCode;
        private String options;
        private String scoringRule;
        private Boolean isReverse = false;
        private Boolean isRequired = true;
    }
}
