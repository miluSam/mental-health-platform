package org.hst.mentalhealth.dto;

import lombok.Data;

@Data
public class SendMessageRequest {
    private String title;
    private String content;
}
