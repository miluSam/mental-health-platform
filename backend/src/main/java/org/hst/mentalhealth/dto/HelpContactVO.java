package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HelpContactVO {
    private Long id;
    private String name;
    private String phone;
    private String address;
    private String hours;
    private Boolean online;
    private String description;
    private Integer sortOrder;
    private Boolean isEnabled;
    private String createdByName;
    private LocalDateTime createdTime;
}
