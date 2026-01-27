package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FeedbackVO {
    private Long id;
    private Long userId;
    private String userName;
    private String feedbackType;
    private String feedbackTypeText;
    private Long relatedId;
    private String relatedName;
    private String title;
    private String content;
    private Integer rating;
    private String status;
    private String statusText;
    private String adminReply;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
