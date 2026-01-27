package org.hst.mentalhealth.dto;

import lombok.Data;

@Data
public class ResourceRequest {
    private String title;
    private String resourceType;
    private String category;
    private String content;
    private String fileUrl;
    private String thumbnail;
    private String tags;
    private Boolean isFeatured;
    private Boolean isPublished;
}
