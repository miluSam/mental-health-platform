package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
@Data
@TableName("operation_logs")
public class OperationLog {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String operationType;
    
    private String operationDesc;
    
    private String requestMethod;
    
    private String requestUrl;
    
    private String ipAddress;
    
    private Long executionTime;
    
    private LogStatus status;
    
    private String errorMessage;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    public enum LogStatus {
        SUCCESS, FAILURE
    }
}
