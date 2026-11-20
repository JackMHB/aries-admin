package com.aries.admin.module.system.controller;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysDataTracer;
import com.aries.admin.module.system.service.SysDataTracerService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字段级数据变动记录查询（借鉴 SmartAdmin dataTracer）：
 * 用户管理页行内"变更记录"入口，按业务数据查询字段级变更轨迹。
 *
 * @author aries
 */
@PermissionModule("system:dataTracer")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/system/data-tracers")
public class SysDataTracerController {

    private final SysDataTracerService dataTracerService;

    /** 分页查询变更轨迹（按业务数据） */
    @GetMapping("/page")
    public Result<Page<SysDataTracer>> page(
            @RequestParam(required = false) Long dataId,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(dataTracerService.page(dataId, type, current, size));
    }
}
