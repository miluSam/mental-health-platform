package org.hst.mentalhealth.dto;

import lombok.Data;

@Data
public class QuestionRequest {
    private Long id;
    private Long scaleId;
    private Long dimensionId;
    private Integer questionNo;
    private String content;
    private String questionType;
    private String options;
    private String scoringRule;
    private Boolean isReverse;
    private Boolean isRequired;
}
