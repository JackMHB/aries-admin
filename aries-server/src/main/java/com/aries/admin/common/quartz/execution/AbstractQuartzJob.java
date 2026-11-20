package com.aries.admin.common.quartz.execution;

import com.aries.admin.common.quartz.constant.ScheduleConstants;
import com.aries.admin.common.quartz.util.JobInvokeUtil;
import com.aries.admin.common.util.SpringUtils;
import com.aries.admin.module.system.entity.SysJob;
import com.aries.admin.module.system.entity.SysJobLog;
import com.aries.admin.module.system.service.ISysJobLogService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

/**
 * 抽象 Quartz 调用
 */
@Slf4j
public abstract class AbstractQuartzJob implements Job {

    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();

    @Override
    public void execute(JobExecutionContext context) {
        SysJob sysJob = new SysJob();
        BeanUtils.copyProperties(context.getMergedJobDataMap().get(ScheduleConstants.TASK_PROPERTIES), sysJob);
        try {
            before(context, sysJob);
            doExecute(context, sysJob);
            after(context, sysJob, null);
        } catch (Exception e) {
            log.error("任务执行异常 - ：", e);
            after(context, sysJob, e);
        }
    }

    protected void before(JobExecutionContext context, SysJob sysJob) {
        START_TIME.set(System.currentTimeMillis());
    }

    protected void after(JobExecutionContext context, SysJob sysJob, Exception e) {
        Long start = START_TIME.get();
        START_TIME.remove();
        long runMs = System.currentTimeMillis() - (start == null ? System.currentTimeMillis() : start);

        SysJobLog jobLog = new SysJobLog();
        jobLog.setJobName(sysJob.getJobName());
        jobLog.setJobGroup(sysJob.getJobGroup());
        jobLog.setInvokeTarget(sysJob.getInvokeTarget());
        jobLog.setJobMessage(sysJob.getJobName() + " 总共耗时：" + runMs + "毫秒");
        jobLog.setCreateTime(LocalDateTime.now());
        if (e != null) {
            jobLog.setStatus("1");
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            String errorMsg = StringUtils.hasText(sw.toString()) ? sw.toString() : e.getMessage();
            if (errorMsg != null && errorMsg.length() > 2000) {
                errorMsg = errorMsg.substring(0, 2000);
            }
            jobLog.setExceptionInfo(errorMsg);
        } else {
            jobLog.setStatus("0");
        }

        SpringUtils.getBean(ISysJobLogService.class).addJobLog(jobLog);
    }

    protected abstract void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception;
}
