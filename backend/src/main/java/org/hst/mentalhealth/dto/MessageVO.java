package org.hst.mentalhealth.dto;

import lombok.Data;

@Data
public class MessageVO {
    private Long id;
    private String type;
    private String title;
    private String content;
    private String time;
    private Boolean isRead;
    private Long relatedId;
    private String senderName;
}
