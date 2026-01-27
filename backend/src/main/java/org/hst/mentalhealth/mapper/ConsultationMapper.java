package org.hst.mentalhealth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.hst.mentalhealth.entity.Consultation;

/**
 * 咨询预约Mapper
 */
@Mapper
public interface ConsultationMapper extends BaseMapper<Consultation> {
}
