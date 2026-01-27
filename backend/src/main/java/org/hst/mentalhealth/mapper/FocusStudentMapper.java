package org.hst.mentalhealth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.hst.mentalhealth.entity.FocusStudent;

/**
 * 重点关注学生Mapper
 */
@Mapper
public interface FocusStudentMapper extends BaseMapper<FocusStudent> {
}
