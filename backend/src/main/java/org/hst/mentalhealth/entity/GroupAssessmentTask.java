package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 团体测评任务实体
 */
@Data
@TableName("group_assessment_tasks")
public class GroupAssessmentTask {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 任务名称 */
    private String taskName;
    
    /** 量表ID */
    private Long scaleId;
    
    /** 目标类型 */
    @TableField("target_type")
    private TargetType targetType;
    
    /** 目标值（学院/专业/年级/班级名称） */
    private String targetValue;
    
    /** 目标条件(JSON) */
    private String targetCriteria;
    
    /** 任务描述 */
    private String description;
    
    /** 开始时间 */
    private LocalDateTime startTime;
    
    /** 结束时间 - 映射到数据库的 end_time 列 */
    @TableField("end_time")
    private LocalDateTime endTime;
    
    /** 任务状态 */
    @TableField("status")
    private TaskStatus status;
    
    /** 目标人数 - 映射到数据库的 total_target 列 */
    @TableField("total_target")
    private Integer totalTarget;
    
    /** 已完成人数 */
    private Integer completedCount;
    
    /** 创建人ID */
    private Long createdBy;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    // 兼容方法 - deadline 别名
    public LocalDateTime getDeadline() {
        return endTime;
    }
    
    public void setDeadline(LocalDateTime deadline) {
        this.endTime = deadline;
    }
    
    // 兼容方法 - targetCount 别名
    public Integer getTargetCount() {
        return totalTarget;
    }
    
    public void setTargetCount(Integer count) {
        this.totalTarget = count;
    }
    
    public enum TargetType {
        ALL,      // 全部学生
        COLLEGE,  // 按学院
        MAJOR,    // 按专业
        GRADE,    // 按年级
        CLASS     // 按班级
    }
    
    public enum TaskStatus {
        DRAFT,      // 草稿
        PUBLISHED,  // 已发布
        COMPLETED,  // 已完成
        CANCELLED   // 已取消
    }
}
