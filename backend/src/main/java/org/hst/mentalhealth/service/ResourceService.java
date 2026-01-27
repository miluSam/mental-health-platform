package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.ResourceRequest;
import org.hst.mentalhealth.dto.ResourceVO;
import java.util.List;

public interface ResourceService {
    
    // 公共接口
    PageResult<ResourceVO> getPublishedResources(String resourceType, String category, String keyword, Integer page, Integer size);
    
    ResourceVO getResourceDetail(Long id);
    
    void incrementViewCount(Long id);
    
    void likeResource(Long userId, Long resourceId);
    
    // 管理接口（管理员+教师）
    PageResult<ResourceVO> getAllResources(String resourceType, String category, Boolean isPublished, Integer page, Integer size);
    
    ResourceVO createResource(Long userId, ResourceRequest request);
    
    ResourceVO updateResource(Long userId, Long id, ResourceRequest request);
    
    void deleteResource(Long userId, Long id);
    
    void publishResource(Long userId, Long id, Boolean publish);
    
    void setFeatured(Long userId, Long id, Boolean featured);
}
