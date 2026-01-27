package org.hst.mentalhealth.dto;

import lombok.Data;

@Data
public class FeedbackRequest {
    private String feedbackType;
    private Long relatedId;
    private String title;
    private String content;
    private Integer rating;
}
