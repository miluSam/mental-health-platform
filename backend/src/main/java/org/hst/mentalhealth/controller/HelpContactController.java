package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.HelpContactRequest;
import org.hst.mentalhealth.dto.HelpContactVO;
import org.hst.mentalhealth.service.HelpContactService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 求助渠道控制器 - 公共接口
 */
@RestController
@RequestMapping("/help-contacts")
@RequiredArgsConstructor
public class HelpContactController {
    
    private final HelpContactService helpContactService;
    
    @GetMapping
    public Result<List<HelpContactVO>> getEnabledContacts() {
        try {
            List<HelpContactVO> contacts = helpContactService.getEnabledContacts();
            return Result.success(contacts);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
