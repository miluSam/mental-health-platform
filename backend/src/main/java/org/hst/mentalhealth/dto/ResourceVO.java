package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ResourceVO {
    private Long id;
    private String title;
    private String resourceType;
    private String resourceTypeText;
    private String category;
    private String categoryText;
    private String content;
    private String fileUrl;
    private String thumbnail;
    private String tags;
    private Integer viewCount;
    private Integer likeCount;
    private Boolean isFeatured;
    private Boolean isPublished;
    private String createdByName;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
