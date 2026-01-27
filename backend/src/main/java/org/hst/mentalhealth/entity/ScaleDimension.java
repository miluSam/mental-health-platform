package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 量表维度实体类
 */
@Data
@TableName("scale_dimensions")
public class ScaleDimension {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long scaleId;
    
    private String name;
    
    private String code;
    
    private String description;
    
    private BigDecimal weight;
    
    private Integer minScore;
    
    private Integer maxScore;
    
    private Integer orderNum;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
