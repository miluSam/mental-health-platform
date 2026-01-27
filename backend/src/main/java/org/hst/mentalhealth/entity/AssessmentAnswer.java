package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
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
    
    private String answerContent;
    
    private BigDecimal score;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime answerTime;
}
