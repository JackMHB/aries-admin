package com.aries.admin.module.system.service.impl;

import com.aries.admin.common.quartz.constant.ScheduleConstants;
import com.aries.admin.common.quartz.util.JobInvokeUtil;
import com.aries.admin.common.quartz.util.ScheduleUtils;
import com.aries.admin.framework.base.service.impl.BaseServiceImpl;
import com.aries.admin.module.system.entity.SysJob;
import com.aries.admin.module.system.service.ISysJobService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDataMap;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;


/**
 * 定时任务 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysJobServiceImpl extends BaseServiceImpl<SysJob> implements ISysJobService {

    private final Scheduler scheduler;

    @PostConstruct
    @Override
    public void init() throws SchedulerException {
        scheduler.clear();
        List<SysJob> jobList = this.list();
        for (SysJob job : jobList) {
            ScheduleUtils.createScheduleJob(scheduler, job);
        }
        log.info("定时任务初始化完成，共加载 {} 个任务", jobList.size());
    }

    @Override
    public Page<SysJob> selectJobPage(Page<SysJob> page, SysJob job) {
        QueryWrapper query = new QueryWrapper<>();
        if (StringUtils.hasText(job.getJobName())) {
            query.like("job_name", job.getJobName());
        }
        if (StringUtils.hasText(job.getJobGroup())) {
            query.eq("job_group", job.getJobGroup());
        }
        if (StringUtils.hasText(job.getStatus())) {
            query.eq("status", job.getStatus());
        }
        if (StringUtils.hasText(job.getInvokeTarget())) {
            query.like("invoke_target", job.getInvokeTarget());
        }
        query.orderByDesc("id");
        return this.page(page, query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertJob(SysJob job) throws SchedulerException {
        if (!JobInvokeUtil.isValidCron(job.getCronExpression())) {
            throw new IllegalArgumentException("Cron表达式不正确");
        }
        validateInvokeTargetWhitelist(job.getInvokeTarget());
        job.setStatus(ScheduleConstants.STATUS_PAUSE);
        boolean success = this.save(job);
        if (success) {
            ScheduleUtils.createScheduleJob(scheduler, job);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateJob(SysJob job) throws SchedulerException {
        if (!JobInvokeUtil.isValidCron(job.getCronExpression())) {
            throw new IllegalArgumentException("Cron表达式不正确");
        }
        validateInvokeTargetWhitelist(job.getInvokeTarget());
        SysJob properties = this.getById(job.getId());
        boolean success = this.updateById(job);
        if (success) {
            updateSchedulerJob(job, properties.getJobGroup());
        }
        return success;
    }

    private void updateSchedulerJob(SysJob job, String jobGroup) throws SchedulerException {
        Long jobId = job.getId();
        JobKey jobKey = ScheduleUtils.getJobKey(jobId, jobGroup);
        if (scheduler.checkExists(jobKey)) {
            scheduler.deleteJob(jobKey);
        }
        ScheduleUtils.createScheduleJob(scheduler, job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteJobByIds(Long[] jobIds) throws SchedulerException {
        for (Long jobId : jobIds) {
            SysJob job = this.getById(jobId);
            if (job == null) {
                continue;
            }
            this.removeById(jobId);
            scheduler.deleteJob(ScheduleUtils.getJobKey(jobId, job.getJobGroup()));
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changeStatus(SysJob job) throws SchedulerException {
        String status = job.getStatus();
        SysJob dbJob = this.getById(job.getId());
        if (dbJob == null) {
            return false;
        }
        dbJob.setStatus(status);
        boolean success = this.updateById(dbJob);
        if (!success) {
            return false;
        }
        if (ScheduleConstants.STATUS_NORMAL.equals(status)) {
            scheduler.resumeJob(ScheduleUtils.getJobKey(dbJob.getId(), dbJob.getJobGroup()));
        } else if (ScheduleConstants.STATUS_PAUSE.equals(status)) {
            scheduler.pauseJob(ScheduleUtils.getJobKey(dbJob.getId(), dbJob.getJobGroup()));
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean run(SysJob job) throws SchedulerException {
        SysJob dbJob = this.getById(job.getId());
        if (dbJob == null) {
            return false;
        }
        JobDataMap dataMap = new JobDataMap();
        dataMap.put(ScheduleConstants.TASK_PROPERTIES, dbJob);
        JobKey jobKey = ScheduleUtils.getJobKey(dbJob.getId(), dbJob.getJobGroup());
        if (scheduler.checkExists(jobKey)) {
            scheduler.triggerJob(jobKey, dataMap);
            return true;
        }
        return false;
    }
    /**
     * 🔴 调用目标白名单校验（规范 10.4.1，创建/修改时即拦截——纵深防御，
     * 与执行时 JobInvokeUtil 白名单双保险）
     */
    private void validateInvokeTargetWhitelist(String invokeTarget) {
        String beanName = JobInvokeUtil.getBeanName(invokeTarget);
        if (JobInvokeUtil.isValidClassName(beanName)) {
            throw new IllegalArgumentException("调用目标禁止使用全限定类名: " + invokeTarget);
        }
        try {
            Object bean = org.springframework.beans.factory.annotation.Configurable.class != null
                    ? com.aries.admin.common.util.SpringUtils.getBean(beanName)
                    : null;
            java.lang.Package pkg = bean.getClass().getPackage();
            if (pkg == null || !pkg.getName().startsWith("com.aries.admin.job.task")) {
                throw new IllegalArgumentException("调用目标不在任务白名单包 com.aries.admin.job.task 内: " + beanName);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("调用目标 Bean 不存在: " + beanName);
        }
    }
}
