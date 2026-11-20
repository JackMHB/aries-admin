package com.aries.admin.module.system.controller;

import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.dto.SysSettingDTO;
import com.aries.admin.module.system.service.ISysSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统配置（站点/注册/登录/密码/邮件/短信/文件/推送/第三方/支付/安全/小程序/公众号）
 */
@RestController
@RequestMapping("/api/v1/system/settings")
@PermissionModule("system:sysSetting")
@RequiredArgsConstructor
public class SysSettingController {

    private final ISysSettingService settingService;

    @GetMapping
    public Result<SysSettingDTO> getAll() {
        return Result.success(settingService.getAll());
    }

    @GetMapping("/public")
    public Result<Map<String, Object>> getPublic() {
        return Result.success(settingService.getPublic());
    }

    @PutMapping
    @OperationLog(title = "系统配置", businessType = BusinessType.UPDATE, description = "保存系统配置")
    public Result<Void> saveAll(@RequestBody SysSettingDTO setting) {
        settingService.saveAll(setting);
        return Result.success();
    }

    @PutMapping("/{group}")
    @OperationLog(title = "系统配置", businessType = BusinessType.UPDATE, description = "保存配置分组：#{#group}")
    public Result<Void> saveGroup(@PathVariable String group, @RequestBody Map<String, String> values) {
        settingService.saveGroup(group, values);
        return Result.success();
    }
}
