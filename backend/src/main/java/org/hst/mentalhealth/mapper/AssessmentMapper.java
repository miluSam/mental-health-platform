package org.hst.mentalhealth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.hst.mentalhealth.entity.Assessment;

import java.util.List;
import java.util.Map;

/**
 * 测评记录Mapper接口
 */
@Mapper
public interface AssessmentMapper extends BaseMapper<Assessment> {
    
    /**
     * 统计各量表使用频率
     */
    @Select("SELECT s.name as scaleName, COUNT(a.id) as count " +
            "FROM assessments a " +
            "JOIN scales s ON a.scale_id = s.id " +
            "WHERE a.status = 'COMPLETED' " +
            "GROUP BY a.scale_id, s.name " +
            "ORDER BY count DESC")
    List<Map<String, Object>> countByScale();
    
    /**
     * 统计风险等级分布
     */
    @Select("SELECT risk_level as riskLevel, COUNT(*) as count " +
            "FROM assessments " +
            "WHERE status = 'COMPLETED' AND risk_level IS NOT NULL " +
            "GROUP BY risk_level")
    List<Map<String, Object>> countByRiskLevel();
}
