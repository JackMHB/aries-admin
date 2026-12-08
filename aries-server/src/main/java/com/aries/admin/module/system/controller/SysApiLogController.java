package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import com.aries.admin.common.result.Result;
import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.dto.ApiLogStatsVO;
import com.aries.admin.module.system.entity.SysApiLog;
import com.aries.admin.module.system.service.ISysApiLogService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 接口日志 Controller
 */
@RestController
@RequestMapping("/api/v1/system/api-logs")
@RequiredArgsConstructor
public class SysApiLogController extends BaseController<SysApiLog, Long> {

    
    private final ISysApiLogService sysApiLogService;

    @Override
    public String permissionModule() {
        return "system:apilog";
    }

    @GetMapping
    public Result<Page<SysApiLog>> pageList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            SysApiLog apiLog) {
        return Result.success(sysApiLogService.selectApiLogPage(Page.of(current, size), apiLog));
    }

    @GetMapping("/stats")
    public Result<ApiLogStatsVO> getStats(
            
            @RequestParam(defaultValue = "24") Integer hours) {
        return Result.success(sysApiLogService.getStats(hours));
    }

    /** 【强制】 审计日志防篡改（规范 10.4.3）：任何角色（含超管）禁止删除 */
    @Override
    public com.aries.admin.common.result.Result<Boolean> deleteById(@org.springframework.web.bind.annotation.PathVariable Long id) {
        com.aries.admin.common.constant.ThreeMemberConstants.assertAuditLogProtected();
        return super.deleteById(id);
    }

    /** 【强制】 审计日志防篡改 */
    @Override
    public com.aries.admin.common.result.Result<Boolean> deleteBatch(@org.springframework.web.bind.annotation.RequestBody java.util.List<Long> ids) {
        com.aries.admin.common.constant.ThreeMemberConstants.assertAuditLogProtected();
        return super.deleteBatch(ids);
    }

    @DeleteMapping
    public Result<Void> clean() {
        com.aries.admin.common.constant.ThreeMemberConstants.assertAuditLogProtected();
        return sysApiLogService.cleanApiLog() ? Result.success() : Result.error("清空失败");
    }

    @PostMapping("/export")
    public Result<List<SysApiLog>> export(@RequestBody SysApiLog apiLog) {
        return Result.success(sysApiLogService.exportApiLog(apiLog));
    }
}
