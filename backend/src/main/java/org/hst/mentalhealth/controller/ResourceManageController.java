package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.ResourceRequest;
import org.hst.mentalhealth.dto.ResourceVO;
import org.hst.mentalhealth.service.ResourceService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 心理健康资源管理控制器 - 管理员/教师接口
 */
@RestController
@RequestMapping("/admin/resources")
@RequiredArgsConstructor
public class ResourceManageController {
    
    private final ResourceService resourceService;
    
    @GetMapping("/list")
    public Result<PageResult<ResourceVO>> getAllResources(
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isPublished,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            PageResult<ResourceVO> result = resourceService.getAllResources(resourceType, category, isPublished, page, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/{id}")
    public Result<ResourceVO> getResourceDetail(@PathVariable Long id) {
        try {
            ResourceVO resource = resourceService.getResourceDetail(id);
            return Result.success(resource);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping
    public Result<ResourceVO> createResource(Authentication authentication, @RequestBody ResourceRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            ResourceVO resource = resourceService.createResource(userId, request);
            return Result.success(resource);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PutMapping("/{id}")
    public Result<ResourceVO> updateResource(Authentication authentication, @PathVariable Long id, @RequestBody ResourceRequest request) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            ResourceVO resource = resourceService.updateResource(userId, id, request);
            return Result.success(resource);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteResource(Authentication authentication, @PathVariable Long id) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            resourceService.deleteResource(userId, id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/publish")
    public Result<Void> publishResource(Authentication authentication, @PathVariable Long id, @RequestParam Boolean publish) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            resourceService.publishResource(userId, id, publish);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/featured")
    public Result<Void> setFeatured(Authentication authentication, @PathVariable Long id, @RequestParam Boolean featured) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            resourceService.setFeatured(userId, id, featured);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
