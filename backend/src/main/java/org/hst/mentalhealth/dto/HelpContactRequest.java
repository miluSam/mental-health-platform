package org.hst.mentalhealth.dto;

import lombok.Data;

@Data
public class HelpContactRequest {
    private String name;
    private String phone;
    private String address;
    private String hours;
    private Boolean online;
    private String description;
    private Integer sortOrder;
    private Boolean isEnabled;
}
