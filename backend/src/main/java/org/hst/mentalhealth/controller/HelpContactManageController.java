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
 * 求助渠道管理控制器 - 管理员/教师接口
 */
@RestController
@RequestMapping("/teacher/help-contacts")
@RequiredArgsConstructor
public class HelpContactManageController {
    
    private final HelpContactService helpContactService;
    
    @GetMapping
    public Result<List<HelpContactVO>> getAllContacts() {
        try {
            List<HelpContactVO> contacts = helpContactService.getAllContacts();
            return Result.success(contacts);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/{id}")
    public Result<HelpContactVO> getContactById(@PathVariable Long id) {
        try {
            HelpContactVO contact = helpContactService.getContactById(id);
            return Result.success(contact);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping
    public Result<HelpContactVO> createContact(Authentication authentication, @RequestBody HelpContactRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            HelpContactVO contact = helpContactService.createContact(userId, request);
            return Result.success(contact);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PutMapping("/{id}")
    public Result<HelpContactVO> updateContact(Authentication authentication, @PathVariable Long id, @RequestBody HelpContactRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            HelpContactVO contact = helpContactService.updateContact(userId, id, request);
            return Result.success(contact);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<?> deleteContact(@PathVariable Long id) {
        try {
            helpContactService.deleteContact(id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/toggle")
    public Result<?> toggleEnabled(Authentication authentication, @PathVariable Long id, @RequestParam Boolean enabled) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            helpContactService.toggleEnabled(userId, id, enabled);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
