package com.aries.admin.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.service.ISysMonitorService;

import java.util.Map;

/**
 * 系统监控控制器
 *
 * @author Aries
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/system/monitor")
@RequiredArgsConstructor
public class SysMonitorController {

    private final ISysMonitorService monitorService;

    /**
     * 获取系统监控信息
     */
    @GetMapping("/info")
    @SaCheckPermission("system:monitor:info")
    public Result<Map<String, Object>> getMonitorInfo() {
        try {
            Map<String, Object> monitorInfo = monitorService.getSimpleMonitorInfo();
            return Result.success(monitorInfo);
        } catch (Exception e) {
            log.error("获取系统监控信息失败", e);
            return Result.error("获取系统监控信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取系统资源使用情况（简化版）
     */
    @GetMapping("/resources")
    @SaCheckPermission("system:monitor:info")
    public Result<Map<String, Object>> getResourceUsage() {
        try {
            Map<String, Object> resourceInfo = monitorService.getResourceUsage();
            return Result.success(resourceInfo);
        } catch (Exception e) {
            log.error("获取系统资源信息失败", e);
            return Result.error("获取系统资源信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取系统告警信息
     * @param cpuThreshold CPU阈值
     * @param memoryThreshold 内存阈值
     * @param diskThreshold 磁盘阈值
     * @param jvmThreshold JVM阈值
     * @return 告警信息
     */
    @GetMapping("/alerts")
    @SaCheckPermission("system:monitor:info")
    public Result<Map<String, Object>> getSystemAlerts(
            @RequestParam(required = false) Double cpuThreshold,
            @RequestParam(required = false) Double memoryThreshold,
            @RequestParam(required = false) Double diskThreshold,
            @RequestParam(required = false) Double jvmThreshold) {
        try {
            Map<String, Object> alerts = monitorService.getSystemAlerts(
                    cpuThreshold, memoryThreshold, diskThreshold, jvmThreshold);
            return Result.success(alerts);
        } catch (Exception e) {
            log.error("获取系统告警信息失败", e);
            return Result.error("获取告警信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取系统性能总览
     * @return 性能总览信息
     */
    @GetMapping("/overview")
    @SaCheckPermission("system:monitor:info")
    public Result<Map<String, Object>> getPerformanceOverview() {
        try {
            Map<String, Object> overview = monitorService.getPerformanceOverview();
            return Result.success(overview);
        } catch (Exception e) {
            log.error("获取系统性能总览失败", e);
            return Result.error("获取性能总览失败: " + e.getMessage());
        }
    }

    /**
     * 获取进程信息
     * @return 进程信息
     */
    @GetMapping("/process")
    @SaCheckPermission("system:monitor:info")
    public Result<Map<String, Object>> getProcessInfo() {
        try {
            Map<String, Object> processInfo = monitorService.getProcessInfo();
            return Result.success(processInfo);
        } catch (Exception e) {
            log.error("获取进程信息失败", e);
            return Result.error("获取进程信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取垃圾回收信息
     * @return GC信息
     */
    @GetMapping("/gc")
    @SaCheckPermission("system:monitor:info")
    public Result<Map<String, Object>> getGcInfo() {
        try {
            Map<String, Object> gcInfo = monitorService.getGcInfo();
            return Result.success(gcInfo);
        } catch (Exception e) {
            log.error("获取垃圾回收信息失败", e);
            return Result.error("获取GC信息失败: " + e.getMessage());
        }
    }
}
