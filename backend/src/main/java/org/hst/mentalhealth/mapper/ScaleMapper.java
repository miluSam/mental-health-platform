package org.hst.mentalhealth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.hst.mentalhealth.entity.Scale;

/**
 * 量表Mapper接口
 */
@Mapper
public interface ScaleMapper extends BaseMapper<Scale> {
    
    @Select("SELECT * FROM scales WHERE code = #{code} LIMIT 1")
    Scale selectByCode(String code);
}
