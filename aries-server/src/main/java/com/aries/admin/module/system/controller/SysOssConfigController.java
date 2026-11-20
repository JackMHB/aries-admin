package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.aries.admin.module.system.entity.SysOssConfig;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.service.ISysOssConfigService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * OSS配置控制器（已并入「系统配置-文件配置」，兼容 system:sysSetting:list）
 *
 * @author Aries.wq
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/system/oss-configs")
@RequiredArgsConstructor
public class SysOssConfigController {

    /** 系统配置权限（文件配置 Tab 入口） */
    private static final String SYS_SETTING = "system:sysSetting:list";

    
    private final ISysOssConfigService ossConfigService;

    @SaCheckPermission(value = {"system:ossConfig:list", SYS_SETTING}, mode = SaMode.OR)
    @GetMapping("/page")
    public Result<Page<SysOssConfig>> page(@RequestParam(value = "current", defaultValue = "1") long current, @RequestParam(value = "size", defaultValue = "10") long size, @RequestParam(value = "configKey", required = false) String configKey, @RequestParam(value = "status", required = false) Integer status) {

        Page<SysOssConfig> page = new Page<>(current, size);
        QueryWrapper queryWrapper = new QueryWrapper<>().eq("is_deleted", 0);

        if (StringUtils.hasText(configKey)) {
            queryWrapper.like("config_key", configKey);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        queryWrapper.orderByDesc("create_time");

        Page<SysOssConfig> result = ossConfigService.selectConfigPage(page, queryWrapper);
        return Result.success(result);
    }

    
    @SaCheckPermission(value = {"system:ossConfig:query", SYS_SETTING}, mode = SaMode.OR)
    @GetMapping("/{id}")
    public Result<SysOssConfig> getById(@PathVariable Long id) {
        SysOssConfig config = ossConfigService.getById(id);
        if (config != null) {
            return Result.success("获取成功", config);
        } else {
            return Result.error("配置不存在");
        }
    }

    
    @SaCheckPermission(value = {"system:ossConfig:query", SYS_SETTING}, mode = SaMode.OR)
    @GetMapping("/by-key/{configKey}")
    public Result<SysOssConfig> getByKey(@PathVariable String configKey) {
        SysOssConfig config = ossConfigService.selectConfigByKey(configKey);
        if (config != null) {
            return Result.success("获取成功", config);
        } else {
            return Result.error("配置不存在");
        }
    }

    @SaCheckPermission(value = {"system:ossConfig:list", SYS_SETTING}, mode = SaMode.OR)
    @GetMapping("/enabled")
    public Result<List<SysOssConfig>> getEnabledConfigs() {
        List<SysOssConfig> configs = ossConfigService.selectEnabledConfigs();
        return Result.success("获取成功", configs);
    }

    @SaCheckPermission(value = {"system:ossConfig:add", SYS_SETTING}, mode = SaMode.OR)
    @PostMapping
    public Result<Void> add(@RequestBody @Validated SysOssConfig config) {
        try {
            boolean success = ossConfigService.saveConfig(config);
            if (success) {
                return Result.success();
            } else {
                return Result.error("新增失败");
            }
        } catch (Exception e) {
            log.error("新增OSS配置失败", e);
            return Result.error("新增失败: " + e.getMessage());
        }
    }

    @SaCheckPermission(value = {"system:ossConfig:edit", SYS_SETTING}, mode = SaMode.OR)
    @PutMapping
    public Result<Void> update(@RequestBody @Validated SysOssConfig config) {
        try {
            boolean success = ossConfigService.updateConfig(config);
            if (success) {
                return Result.success();
            } else {
                return Result.error("修改失败");
            }
        } catch (Exception e) {
            log.error("修改OSS配置失败", e);
            return Result.error("修改失败: " + e.getMessage());
        }
    }

    
    @SaCheckPermission(value = {"system:ossConfig:remove", SYS_SETTING}, mode = SaMode.OR)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            boolean success = ossConfigService.deleteConfig(id);
            if (success) {
                return Result.success();
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除OSS配置失败", e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    
    @SaCheckPermission(value = {"system:ossConfig:remove", SYS_SETTING}, mode = SaMode.OR)
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        try {
            boolean success = ossConfigService.deleteConfigs(ids);
            if (success) {
                return Result.success();
            } else {
                return Result.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除OSS配置失败", e);
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    @SaCheckPermission(value = {"system:ossConfig:edit", SYS_SETTING}, mode = SaMode.OR)
    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        try {
            boolean success = ossConfigService.updateStatus(id, status);
            if (success) {
                return Result.success();
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新OSS配置状态失败", e);
            return Result.error("状态更新失败: " + e.getMessage());
        }
    }

    @SaCheckPermission(value = {"system:ossConfig:test", SYS_SETTING}, mode = SaMode.OR)
    @PostMapping("/test")
    public Result<Void> testConnection(@RequestBody SysOssConfig config) {
        try {
            boolean success = ossConfigService.testConnection(config);
            if (success) {
                return Result.success();
            } else {
                return Result.error("连接测试失败");
            }
        } catch (Exception e) {
            log.error("测试OSS配置连接失败", e);
            return Result.error("连接测试失败: " + e.getMessage());
        }
    }

    @SaCheckPermission(value = {"system:ossConfig:edit", SYS_SETTING}, mode = SaMode.OR)
    @DeleteMapping("/cache")
    public Result<Void> refreshCache() {
        try {
            ossConfigService.refreshCache();
            return Result.success();
        } catch (Exception e) {
            log.error("刷新OSS配置缓存失败", e);
            return Result.error("刷新缓存失败: " + e.getMessage());
        }
    }
}
