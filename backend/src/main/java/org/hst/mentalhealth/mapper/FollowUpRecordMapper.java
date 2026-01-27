package org.hst.mentalhealth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.hst.mentalhealth.entity.FollowUpRecord;

/**
 * 跟进记录Mapper
 */
@Mapper
public interface FollowUpRecordMapper extends BaseMapper<FollowUpRecord> {
}
