package com.aries.admin.common.quartz.execution;

import com.aries.admin.common.quartz.util.JobInvokeUtil;
import com.aries.admin.module.system.entity.SysJob;
import org.quartz.JobExecutionContext;

/**
 * 允许并发执行的定时任务
 */
public class QuartzJobExecution extends AbstractQuartzJob {

    @Override
    protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception {
        JobInvokeUtil.invokeMethod(sysJob);
    }
}
