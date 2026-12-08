package com.aries.admin.module.system.service;

import com.aries.admin.framework.base.service.BaseService;
import com.aries.admin.module.system.entity.SysJobLog;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 定时任务日志 Service
 */
public interface ISysJobLogService extends BaseService<SysJobLog> {

    Page<SysJobLog> selectJobLogPage(Page<SysJobLog> page, SysJobLog jobLog);

    void addJobLog(SysJobLog jobLog);

    boolean cleanJobLog();
}
