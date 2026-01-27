package org.hst.mentalhealth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 开始测评请求DTO
 */
@Data
public class StartAssessmentRequest {
    
    @NotNull(message = "量表ID不能为空")
    private Long scaleId;
}
