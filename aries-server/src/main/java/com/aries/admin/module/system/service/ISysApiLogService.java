package com.aries.admin.module.system.service;

import com.aries.admin.framework.base.service.BaseService;
import com.aries.admin.module.system.dto.ApiLogStatsVO;
import com.aries.admin.module.system.entity.SysApiLog;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 接口日志 Service
 */
public interface ISysApiLogService extends BaseService<SysApiLog> {

    Page<SysApiLog> selectApiLogPage(Page<SysApiLog> page, SysApiLog apiLog);

    boolean insertApiLog(SysApiLog apiLog);

    boolean cleanApiLog();

    List<SysApiLog> exportApiLog(SysApiLog apiLog);

    /** 近 N 小时统计 */
    ApiLogStatsVO getStats(int hours);
}
