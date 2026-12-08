package com.aries.admin.module.system.controller;

import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.entity.SysJob;
import com.aries.admin.module.system.service.ISysJobService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.quartz.SchedulerException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 定时任务 Controller
 */
@RestController
@RequestMapping("/api/v1/system/jobs")
@RequiredArgsConstructor
public class SysJobController extends BaseController<SysJob, Long> {

    private final ISysJobService jobService;

    @Override
    public String permissionModule() {
        return "system:job";
    }

    @GetMapping
    public Result<Page<SysJob>> pageList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            SysJob job) {
        return Result.success(jobService.selectJobPage(Page.of(current, size), job));
    }

    @PostMapping
    @OperationLog(title = "定时任务", businessType = BusinessType.INSERT, description = "新增任务：#{#entity.jobName}")
    @Override
    public Result<Boolean> save(@RequestBody SysJob entity) {
        try {
            return Result.of(jobService.insertJob(entity), "新增成功", "新增失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (SchedulerException e) {
            return Result.error("新增任务失败：" + e.getMessage());
        }
    }

    @PutMapping
    @OperationLog(title = "定时任务", businessType = BusinessType.UPDATE, description = "修改任务：#{#entity.jobName}")
    @Override
    public Result<Boolean> update(@RequestBody SysJob entity) {
        try {
            return Result.of(jobService.updateJob(entity), "修改成功", "修改失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (SchedulerException e) {
            return Result.error("修改任务失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @OperationLog(title = "定时任务", businessType = BusinessType.DELETE, description = "删除任务ID：#{#id}")
    @Override
    public Result<Boolean> deleteById(@PathVariable Long id) {
        try {
            return Result.of(jobService.deleteJobByIds(new Long[]{id}), "删除成功", "删除失败");
        } catch (SchedulerException e) {
            return Result.error("删除任务失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/batch")
    @OperationLog(title = "定时任务", businessType = BusinessType.DELETE, description = "批量删除任务")
    @Override
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        try {
            return Result.of(jobService.deleteJobByIds(ids.toArray(new Long[0])), "批量删除成功", "批量删除失败");
        } catch (SchedulerException e) {
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    @PutMapping("/status")
    @OperationLog(title = "定时任务", businessType = BusinessType.UPDATE, description = "修改任务状态")
    public Result<Boolean> changeStatus(@RequestBody SysJob job) {
        try {
            return Result.of(jobService.changeStatus(job), "状态修改成功", "状态修改失败");
        } catch (SchedulerException e) {
            return Result.error("状态修改失败：" + e.getMessage());
        }
    }

    @PutMapping("/executions")
    @OperationLog(title = "定时任务", businessType = BusinessType.OTHER, description = "立即执行任务：#{#job.jobName}")
    public Result<Boolean> run(@RequestBody SysJob job) {
        try {
            boolean result = jobService.run(job);
            return result ? Result.success("执行成功", true) : Result.error("任务不存在或未启动");
        } catch (SchedulerException e) {
            return Result.error("执行失败：" + e.getMessage());
        }
    }

    @GetMapping("/check-cron")
    public Result<Boolean> checkCron(@RequestParam String cronExpression) {
        return Result.success(com.aries.admin.common.quartz.util.JobInvokeUtil.isValidCron(cronExpression));
    }
}
