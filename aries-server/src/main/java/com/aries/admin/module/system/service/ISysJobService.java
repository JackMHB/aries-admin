package com.aries.admin.module.system.service;

import com.aries.admin.framework.base.service.BaseService;
import com.aries.admin.module.system.entity.SysJob;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.quartz.SchedulerException;

/**
 * 定时任务 Service
 */
public interface ISysJobService extends BaseService<SysJob> {

    Page<SysJob> selectJobPage(Page<SysJob> page, SysJob job);

    boolean insertJob(SysJob job) throws SchedulerException;

    boolean updateJob(SysJob job) throws SchedulerException;

    boolean deleteJobByIds(Long[] jobIds) throws SchedulerException;

    boolean changeStatus(SysJob job) throws SchedulerException;

    boolean run(SysJob job) throws SchedulerException;

    void init() throws SchedulerException;
}
