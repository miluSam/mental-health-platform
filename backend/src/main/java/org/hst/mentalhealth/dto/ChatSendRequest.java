package org.hst.mentalhealth.dto;

import lombok.Data;

@Data
public class ChatSendRequest {
    private Long receiverId;
    private String content;
    private String messageType; // TEXT, IMAGE, FILE
}
