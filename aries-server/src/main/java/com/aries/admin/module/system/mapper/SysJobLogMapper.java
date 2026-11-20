package com.aries.admin.module.system.mapper;

import com.aries.admin.module.base.mapper.BasePlusMapper;
import com.aries.admin.module.system.entity.SysJobLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysJobLogMapper extends BasePlusMapper<SysJobLog> {

    int cleanJobLog();
}
