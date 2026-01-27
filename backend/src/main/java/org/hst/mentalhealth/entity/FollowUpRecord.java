package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 跟进记录实体类
 */
@Data
@TableName("follow_up_records")
public class FollowUpRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long focusStudentId;
    
    private Long teacherId;
    
    private String content;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime recordTime;
}
