package com.aries.admin.module.system.service.impl;

import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.aries.admin.module.system.entity.SysJobLog;
import com.aries.admin.module.system.mapper.SysJobLogMapper;
import com.aries.admin.module.system.service.ISysJobLogService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;


/**
 * 定时任务日志 Service 实现
 */
@Service
@RequiredArgsConstructor
public class SysJobLogServiceImpl extends BaseServiceImpl<SysJobLog> implements ISysJobLogService {

    private final SysJobLogMapper jobLogMapper;

    @Override
    public Page<SysJobLog> selectJobLogPage(Page<SysJobLog> page, SysJobLog jobLog) {
        QueryWrapper query = new QueryWrapper<>();
        if (StringUtils.hasText(jobLog.getJobName())) {
            query.like("job_name", jobLog.getJobName());
        }
        if (StringUtils.hasText(jobLog.getJobGroup())) {
            query.eq("job_group", jobLog.getJobGroup());
        }
        if (StringUtils.hasText(jobLog.getStatus())) {
            query.eq("status", jobLog.getStatus());
        }
        if (StringUtils.hasText(jobLog.getInvokeTarget())) {
            query.like("invoke_target", jobLog.getInvokeTarget());
        }
        query.orderByDesc("create_time");
        return this.page(page, query);
    }

    @Override
    public void addJobLog(SysJobLog jobLog) {
        this.save(jobLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cleanJobLog() {
        return jobLogMapper.cleanJobLog() >= 0;
    }
}
