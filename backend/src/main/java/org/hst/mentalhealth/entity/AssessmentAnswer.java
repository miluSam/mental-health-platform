package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 测评答案实体类
 */
@Data
@TableName("assessment_answers")
public class AssessmentAnswer {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long assessmentId;
    
    private Long questionId;
    
    @TableField("answer_content")
    private String answer;
    
    private Integer score;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
