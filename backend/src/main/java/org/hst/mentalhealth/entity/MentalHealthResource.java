package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 心理健康资源实体类
 */
@Data
@TableName("mental_health_resources")
public class MentalHealthResource {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private ResourceType resourceType;
    
    private ResourceCategory category;
    
    private String content;
    
    private String fileUrl;
    
    private String thumbnail;
    
    private String tags;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Boolean isFeatured;
    
    private Boolean isPublished;
    
    private Long createdBy;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum ResourceType {
        ARTICLE, VIDEO, AUDIO, DOCUMENT, LINK
    }
    
    public enum ResourceCategory {
        KNOWLEDGE, TECHNIQUE, CASE_STUDY, HELP_GUIDE
    }
}
