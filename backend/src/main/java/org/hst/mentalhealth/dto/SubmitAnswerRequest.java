package org.hst.mentalhealth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交答案请求DTO
 */
@Data
public class SubmitAnswerRequest {
    
    @NotNull(message = "测评ID不能为空")
    private Long assessmentId;
    
    private List<AnswerItem> answers;
    
    // 是否完成测评
    private Boolean isComplete = false;
    
    @Data
    public static class AnswerItem {
        private Long questionId;
        private String answer;
        private Integer score;
    }
}
