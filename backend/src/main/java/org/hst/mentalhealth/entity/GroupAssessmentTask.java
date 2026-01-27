package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 团体测评任务实体类
 */
@Data
@TableName("group_assessment_tasks")
public class GroupAssessmentTask {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String taskName;
    
    private Long scaleId;
    
    private Long createdBy;
    
    private TargetType targetType;
    
    private String targetCriteria;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private String description;
    
    private TaskStatus status;
    
    private Integer totalTarget;
    
    private Integer completedCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum TargetType {
        ALL, GRADE, MAJOR, COLLEGE, CLASS
    }
    
    public enum TaskStatus {
        DRAFT, PUBLISHED, COMPLETED, CANCELLED
    }
}
