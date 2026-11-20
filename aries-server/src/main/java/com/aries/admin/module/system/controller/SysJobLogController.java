package com.aries.admin.module.system.controller;

import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.entity.SysJobLog;
import com.aries.admin.module.system.service.ISysJobLogService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 定时任务日志 Controller
 */
@RestController
@RequestMapping("/api/v1/system/job-logs")
@PermissionModule("system:job")
@RequiredArgsConstructor
public class SysJobLogController {

    private final ISysJobLogService jobLogService;

    @GetMapping
    public Result<Page<SysJobLog>> pageList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            SysJobLog jobLog) {
        return Result.success(jobLogService.selectJobLogPage(Page.of(current, size), jobLog));
    }

    @GetMapping("/{id}")
    public Result<SysJobLog> getById(@PathVariable Long id) {
        return Result.success(jobLogService.getById(id));
    }

    @DeleteMapping("/{id}")
    @OperationLog(title = "定时任务日志", businessType = BusinessType.DELETE, description = "删除任务日志")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        return Result.of(jobLogService.removeById(id), "删除成功", "删除失败");
    }

    @DeleteMapping("/batch")
    @OperationLog(title = "定时任务日志", businessType = BusinessType.DELETE, description = "批量删除任务日志")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        return Result.of(jobLogService.removeByIds(ids), "批量删除成功", "批量删除失败");
    }

    @DeleteMapping
    @OperationLog(title = "定时任务日志", businessType = BusinessType.CLEAN, description = "清空任务日志")
    public Result<Void> clean() {
        return jobLogService.cleanJobLog() ? Result.success() : Result.error("清空失败");
    }
}
