package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.ResourceRequest;
import org.hst.mentalhealth.dto.ResourceVO;
import java.util.List;
import java.util.Set;

public interface ResourceService {
    
    // 公共接口
    PageResult<ResourceVO> getPublishedResources(String resourceType, String category, String keyword, Integer page, Integer size);
    
    ResourceVO getResourceDetail(Long id);
    
    void incrementViewCount(Long id);
    
    /**
     * 点赞资源
     * @return true表示点赞成功，false表示已经点过赞
     */
    boolean likeResource(Long userId, Long resourceId);
    
    /**
     * 取消点赞
     * @return true表示取消成功，false表示未点过赞
     */
    boolean unlikeResource(Long userId, Long resourceId);
    
    /**
     * 检查用户是否已点赞某资源
     */
    boolean hasLiked(Long userId, Long resourceId);
    
    /**
     * 批量检查用户是否已点赞
     */
    Set<Long> getLikedResourceIds(Long userId, List<Long> resourceIds);
    
    // 管理接口（管理员+教师）
    PageResult<ResourceVO> getAllResources(String resourceType, String category, Boolean isPublished, Integer page, Integer size);
    
    ResourceVO createResource(Long userId, ResourceRequest request);
    
    ResourceVO updateResource(Long userId, Long id, ResourceRequest request);
    
    void deleteResource(Long userId, Long id);
    
    void publishResource(Long userId, Long id, Boolean publish);
    
    void setFeatured(Long userId, Long id, Boolean featured);
}
