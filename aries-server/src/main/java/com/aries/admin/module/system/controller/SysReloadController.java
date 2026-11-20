package com.aries.admin.module.system.controller;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysReloadItem;
import com.aries.admin.module.system.service.impl.SysReloadServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 配置热更新管理（借鉴 SmartAdmin reload）：查看热更新项与命令注册状态，触发即时重载。
 * 非标准 CRUD 页面，不继承 BaseController。
 *
 * @author aries
 */
@PermissionModule("system:reload")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/system/reloads")
public class SysReloadController {

    private final SysReloadServiceImpl reloadService;

    @GetMapping("/page")
    public Result<Page<SysReloadItem>> pageList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(reloadService.pageList(current, size));
    }

    /** 触发指定热更新项（body 可空，tag 也可走查询参数） */
    @PostMapping("/executions")
    public Result<String> executions(
            @RequestBody(required = false) Map<String, String> body,
            @RequestParam(required = false) String tag) {
        String target = (body != null && body.get("tag") != null) ? body.get("tag") : tag;
        return Result.success("重载成功", reloadService.executions(target));
    }
}
