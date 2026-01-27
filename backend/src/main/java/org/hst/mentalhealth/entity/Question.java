package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 测评题目实体类
 */
@Data
@TableName("questions")
public class Question {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long scaleId;
    
    private Long dimensionId;
    
    private Integer questionNo;
    
    private Integer orderNum;
    
    private String content;
    
    private QuestionType questionType;
    
    private String options;
    
    private String scoringRule;
    
    private Boolean isReverse;
    
    private Boolean isRequired;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    public enum QuestionType {
        SINGLE_CHOICE, MULTIPLE_CHOICE, SCALE, TEXT
    }
    
    // 兼容方法
    public Integer getOrderNum() {
        return orderNum != null ? orderNum : questionNo;
    }
}
