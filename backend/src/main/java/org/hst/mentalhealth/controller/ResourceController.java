package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.ResourceRequest;
import org.hst.mentalhealth.dto.ResourceVO;
import org.hst.mentalhealth.service.ResourceService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 心理健康资源控制器 - 公共接口
 */
@RestController
@RequestMapping("/resources")
@RequiredArgsConstructor
public class ResourceController {
    
    private final ResourceService resourceService;
    
    @GetMapping("/list")
    public Result<PageResult<ResourceVO>> getPublishedResources(
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            PageResult<ResourceVO> result = resourceService.getPublishedResources(resourceType, category, keyword, page, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/{id}")
    public Result<ResourceVO> getResourceDetail(@PathVariable Long id) {
        try {
            resourceService.incrementViewCount(id);
            ResourceVO resource = resourceService.getResourceDetail(id);
            return Result.success(resource);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> likeResource(@PathVariable Long id, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            boolean success = resourceService.likeResource(userId, id);
            if (success) {
                return Result.success(Map.of("liked", true, "message", "点赞成功"));
            } else {
                return Result.success(Map.of("liked", false, "message", "您已经点过赞了"));
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @DeleteMapping("/{id}/like")
    public Result<Map<String, Object>> unlikeResource(@PathVariable Long id, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            boolean success = resourceService.unlikeResource(userId, id);
            if (success) {
                return Result.success(Map.of("unliked", true, "message", "取消点赞成功"));
            } else {
                return Result.success(Map.of("unliked", false, "message", "您还没有点过赞"));
            }
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/{id}/liked")
    public Result<Boolean> hasLiked(@PathVariable Long id, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            boolean liked = resourceService.hasLiked(userId, id);
            return Result.success(liked);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/liked-ids")
    public Result<Set<Long>> getLikedResourceIds(@RequestBody List<Long> resourceIds, Authentication authentication) {
        try {
            Long userId = Long.parseLong(authentication.getName());
            Set<Long> likedIds = resourceService.getLikedResourceIds(userId, resourceIds);
            return Result.success(likedIds);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
