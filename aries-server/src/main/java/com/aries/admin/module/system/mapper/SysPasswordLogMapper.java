package com.aries.admin.module.system.mapper;

import com.aries.admin.framework.base.mapper.BasePlusMapper;
import com.aries.admin.module.system.entity.SysPasswordLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 密码修改历史 Mapper
 *
 * @author aries
 */
@Mapper
public interface SysPasswordLogMapper extends BasePlusMapper<SysPasswordLog> {
}
