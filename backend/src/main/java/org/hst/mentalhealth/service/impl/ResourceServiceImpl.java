package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.ResourceRequest;
import org.hst.mentalhealth.dto.ResourceVO;
import org.hst.mentalhealth.entity.MentalHealthResource;
import org.hst.mentalhealth.entity.ResourceLike;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.MentalHealthResourceMapper;
import org.hst.mentalhealth.mapper.ResourceLikeMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.ResourceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {
    
    private final MentalHealthResourceMapper resourceMapper;
    private final ResourceLikeMapper resourceLikeMapper;
    private final UserMapper userMapper;
    
    @Override
    public PageResult<ResourceVO> getPublishedResources(String resourceType, String category, String keyword, Integer page, Integer size) {
        LambdaQueryWrapper<MentalHealthResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MentalHealthResource::getIsPublished, true);
        
        if (StringUtils.hasText(resourceType)) {
            wrapper.eq(MentalHealthResource::getResourceType, parseResourceType(resourceType));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(MentalHealthResource::getCategory, parseCategory(category));
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(MentalHealthResource::getTitle, keyword)
                    .or().like(MentalHealthResource::getContent, keyword)
                    .or().like(MentalHealthResource::getTags, keyword));
        }
        wrapper.orderByDesc(MentalHealthResource::getIsFeatured)
               .orderByDesc(MentalHealthResource::getCreatedTime);
        
        Page<MentalHealthResource> pageParam = new Page<>(page, size);
        Page<MentalHealthResource> result = resourceMapper.selectPage(pageParam, wrapper);
        
        List<ResourceVO> voList = result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(result, voList);
    }
    
    @Override
    public ResourceVO getResourceDetail(Long id) {
        MentalHealthResource resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }
        return toVO(resource);
    }
    
    @Override
    public void incrementViewCount(Long id) {
        MentalHealthResource resource = resourceMapper.selectById(id);
        if (resource != null) {
            resource.setViewCount(resource.getViewCount() == null ? 1 : resource.getViewCount() + 1);
            resourceMapper.updateById(resource);
        }
    }
    
    @Override
    @Transactional
    public boolean likeResource(Long userId, Long resourceId) {
        // 检查是否已点赞
        if (hasLiked(userId, resourceId)) {
            return false;
        }
        
        // 添加点赞记录
        ResourceLike like = new ResourceLike();
        like.setUserId(userId);
        like.setResourceId(resourceId);
        like.setCreatedTime(LocalDateTime.now());
        resourceLikeMapper.insert(like);
        
        // 更新资源点赞数
        MentalHealthResource resource = resourceMapper.selectById(resourceId);
        if (resource != null) {
            resource.setLikeCount(resource.getLikeCount() == null ? 1 : resource.getLikeCount() + 1);
            resourceMapper.updateById(resource);
        }
        return true;
    }
    
    @Override
    @Transactional
    public boolean unlikeResource(Long userId, Long resourceId) {
        // 查找点赞记录
        LambdaQueryWrapper<ResourceLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceLike::getUserId, userId)
               .eq(ResourceLike::getResourceId, resourceId);
        ResourceLike like = resourceLikeMapper.selectOne(wrapper);
        
        if (like == null) {
            return false;
        }
        
        // 删除点赞记录
        resourceLikeMapper.deleteById(like.getId());
        
        // 更新资源点赞数
        MentalHealthResource resource = resourceMapper.selectById(resourceId);
        if (resource != null && resource.getLikeCount() != null && resource.getLikeCount() > 0) {
            resource.setLikeCount(resource.getLikeCount() - 1);
            resourceMapper.updateById(resource);
        }
        return true;
    }
    
    @Override
    public boolean hasLiked(Long userId, Long resourceId) {
        LambdaQueryWrapper<ResourceLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceLike::getUserId, userId)
               .eq(ResourceLike::getResourceId, resourceId);
        return resourceLikeMapper.selectCount(wrapper) > 0;
    }
    
    @Override
    public Set<Long> getLikedResourceIds(Long userId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return new HashSet<>();
        }
        LambdaQueryWrapper<ResourceLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceLike::getUserId, userId)
               .in(ResourceLike::getResourceId, resourceIds);
        List<ResourceLike> likes = resourceLikeMapper.selectList(wrapper);
        return likes.stream().map(ResourceLike::getResourceId).collect(Collectors.toSet());
    }
    
    @Override
    public PageResult<ResourceVO> getAllResources(String resourceType, String category, Boolean isPublished, Integer page, Integer size) {
        LambdaQueryWrapper<MentalHealthResource> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(resourceType)) {
            wrapper.eq(MentalHealthResource::getResourceType, parseResourceType(resourceType));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(MentalHealthResource::getCategory, parseCategory(category));
        }
        if (isPublished != null) {
            wrapper.eq(MentalHealthResource::getIsPublished, isPublished);
        }
        wrapper.orderByDesc(MentalHealthResource::getCreatedTime);
        
        Page<MentalHealthResource> pageParam = new Page<>(page, size);
        Page<MentalHealthResource> result = resourceMapper.selectPage(pageParam, wrapper);
        
        List<ResourceVO> voList = result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(result, voList);
    }
    
    @Override
    public ResourceVO createResource(Long userId, ResourceRequest request) {
        MentalHealthResource resource = new MentalHealthResource();
        resource.setTitle(request.getTitle());
        resource.setResourceType(parseResourceType(request.getResourceType()));
        resource.setCategory(parseCategory(request.getCategory()));
        resource.setContent(request.getContent());
        resource.setFileUrl(request.getFileUrl());
        resource.setThumbnail(request.getThumbnail());
        resource.setTags(request.getTags());
        resource.setIsFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false);
        resource.setIsPublished(request.getIsPublished() != null ? request.getIsPublished() : false);
        resource.setViewCount(0);
        resource.setLikeCount(0);
        resource.setCreatedBy(userId);
        resource.setCreatedTime(LocalDateTime.now());
        resource.setUpdatedTime(LocalDateTime.now());
        
        resourceMapper.insert(resource);
        return toVO(resource);
    }
    
    @Override
    public ResourceVO updateResource(Long userId, Long id, ResourceRequest request) {
        MentalHealthResource resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }
        
        resource.setTitle(request.getTitle());
        resource.setResourceType(parseResourceType(request.getResourceType()));
        resource.setCategory(parseCategory(request.getCategory()));
        resource.setContent(request.getContent());
        resource.setFileUrl(request.getFileUrl());
        resource.setThumbnail(request.getThumbnail());
        resource.setTags(request.getTags());
        if (request.getIsFeatured() != null) resource.setIsFeatured(request.getIsFeatured());
        if (request.getIsPublished() != null) resource.setIsPublished(request.getIsPublished());
        resource.setUpdatedTime(LocalDateTime.now());
        
        resourceMapper.updateById(resource);
        return toVO(resource);
    }
    
    @Override
    public void deleteResource(Long userId, Long id) {
        resourceMapper.deleteById(id);
    }
    
    @Override
    public void publishResource(Long userId, Long id, Boolean publish) {
        MentalHealthResource resource = resourceMapper.selectById(id);
        if (resource != null) {
            resource.setIsPublished(publish);
            resource.setUpdatedTime(LocalDateTime.now());
            resourceMapper.updateById(resource);
        }
    }
    
    @Override
    public void setFeatured(Long userId, Long id, Boolean featured) {
        MentalHealthResource resource = resourceMapper.selectById(id);
        if (resource != null) {
            resource.setIsFeatured(featured);
            resource.setUpdatedTime(LocalDateTime.now());
            resourceMapper.updateById(resource);
        }
    }
    
    private ResourceVO toVO(MentalHealthResource resource) {
        ResourceVO vo = new ResourceVO();
        vo.setId(resource.getId());
        vo.setTitle(resource.getTitle());
        vo.setResourceType(resource.getResourceType() != null ? resource.getResourceType().name() : null);
        vo.setResourceTypeText(getResourceTypeText(resource.getResourceType()));
        vo.setCategory(resource.getCategory() != null ? resource.getCategory().name() : null);
        vo.setCategoryText(getCategoryText(resource.getCategory()));
        vo.setContent(resource.getContent());
        vo.setFileUrl(resource.getFileUrl());
        vo.setThumbnail(resource.getThumbnail());
        vo.setTags(resource.getTags());
        vo.setViewCount(resource.getViewCount());
        vo.setLikeCount(resource.getLikeCount());
        vo.setIsFeatured(resource.getIsFeatured());
        vo.setIsPublished(resource.getIsPublished());
        vo.setCreatedTime(resource.getCreatedTime());
        vo.setUpdatedTime(resource.getUpdatedTime());
        
        if (resource.getCreatedBy() != null) {
            User user = userMapper.selectById(resource.getCreatedBy());
            if (user != null) {
                // 优先使用真实姓名，如果为空则使用用户名
                String displayName = user.getRealName();
                if (displayName == null || displayName.trim().isEmpty()) {
                    displayName = user.getUsername();
                }
                vo.setCreatedByName(displayName);
            }
        }
        return vo;
    }
    
    private String getResourceTypeText(MentalHealthResource.ResourceType type) {
        if (type == null) return "未知";
        return switch (type) {
            case ARTICLE -> "文章";
            case VIDEO -> "视频";
            case AUDIO -> "音频";
            case DOCUMENT -> "文档";
            case LINK -> "链接";
        };
    }
    
    private String getCategoryText(MentalHealthResource.ResourceCategory category) {
        if (category == null) return "未知";
        return switch (category) {
            case KNOWLEDGE -> "心理知识";
            case TECHNIQUE -> "调节技巧";
            case CASE_STUDY -> "案例分析";
            case HELP_GUIDE -> "求助指南";
        };
    }
    
    private MentalHealthResource.ResourceType parseResourceType(String type) {
        if (type == null) return MentalHealthResource.ResourceType.ARTICLE;
        try {
            return MentalHealthResource.ResourceType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            return MentalHealthResource.ResourceType.ARTICLE;
        }
    }
    
    private MentalHealthResource.ResourceCategory parseCategory(String category) {
        if (category == null) return MentalHealthResource.ResourceCategory.KNOWLEDGE;
        try {
            return MentalHealthResource.ResourceCategory.valueOf(category.toUpperCase());
        } catch (Exception e) {
            return MentalHealthResource.ResourceCategory.KNOWLEDGE;
        }
    }
}
