package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.User;

/**
 * 用户查询请求DTO
 */
@Data
public class UserQueryRequest {
    private Integer page = 1;
    private Integer size = 10;
    private User.UserType userType;
    private User.UserStatus status;
    private String keyword;
}
