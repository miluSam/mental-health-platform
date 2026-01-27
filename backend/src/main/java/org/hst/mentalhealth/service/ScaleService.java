package org.hst.mentalhealth.service;

import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.ScaleRequest;
import org.hst.mentalhealth.dto.ScaleVO;
import org.hst.mentalhealth.entity.Scale;

/**
 * 量表管理服务接口
 */
public interface ScaleService {
    
    /**
     * 分页查询量表列表
     */
    PageResult<ScaleVO> getScaleList(Integer page, Integer size, Scale.ScaleCategory category, 
                                      Boolean isPublic, Boolean isActive, String keyword);
    
    /**
     * 获取量表详情
     */
    ScaleVO getScaleDetail(Long scaleId);
    
    /**
     * 创建量表
     */
    Long createScale(ScaleRequest request, Long createdBy);
    
    /**
     * 更新量表
     */
    void updateScale(ScaleRequest request);
    
    /**
     * 删除量表
     */
    void deleteScale(Long scaleId);
    
    /**
     * 设置量表是否对学生开放
     */
    void setScalePublic(Long scaleId, Boolean isPublic);
    
    /**
     * 设置量表启用状态
     */
    void setScaleActive(Long scaleId, Boolean isActive);
    
    /**
     * 统计量表数量
     */
    Long countScales(Boolean isActive);
    
    /**
     * 获取量表选项列表（用于下拉选择）
     */
    java.util.List<java.util.Map<String, Object>> getScaleOptions();
}
