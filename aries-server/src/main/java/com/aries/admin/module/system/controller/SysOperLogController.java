package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.entity.SysOperLog;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.util.ExcelUtils;
import com.aries.admin.module.system.service.ISysOperLogService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 系统操作日志Controller
 * 继承BaseController获得基础的增删改查功能
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/operation-logs")
@RequiredArgsConstructor
public class SysOperLogController extends BaseController<SysOperLog, Long> {

    
    private final ISysOperLogService sysOperLogService;

    @Override
    public String permissionModule() {
        return "system:operlog";
    }

    // 继承BaseController后自动拥有基础的增删改查功能：
    // GET    /system/operlog/list           - 获取所有操作日志
    // GET    /system/operlog/{id}           - 根据ID获取操作日志
    // GET    /system/operlog/page           - 分页查询操作日志
    // POST   /system/operlog                - 新增操作日志
    // PUT    /system/operlog                - 更新操作日志
    // DELETE /system/operlog/{id}           - 删除操作日志
    // DELETE /system/operlog/batch          - 批量删除操作日志

    /**
     *  根据条件分页查询操作日志
     */
    @GetMapping
    public Result<Page<SysOperLog>> getByCondition(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            SysOperLog operLog) {
        // 使用Service层方法，这些方法在Service实现类中定义
        Page<SysOperLog> logs = sysOperLogService.selectOperLogPage(Page.of(current, size), operLog);
        return Result.success(logs);
    }

    /**
     * 根据用户名查询操作日志
     */
    @GetMapping("/user/{userName}")
    public Result<List<SysOperLog>> getByUserName(@PathVariable String userName) {
        // 使用Service层的方法，这些方法在Service实现类中定义
        List<SysOperLog> logs = sysOperLogService.selectByOperName(userName);
        return Result.success(logs);
    }

    /**
     * 根据操作类型查询操作日志
     */
    @GetMapping("/type/{operType}")
    public Result<List<SysOperLog>> getByOperType(@PathVariable Integer operType) {
        List<SysOperLog> logs = sysOperLogService.selectByBusinessType(operType);
        return Result.success(logs);
    }

    /**
     * 根据状态查询操作日志
     */
    @GetMapping("/status/{status}")
    public Result<List<SysOperLog>> getByStatus(@PathVariable Integer status) {
        List<SysOperLog> logs = sysOperLogService.selectByStatus(status);
        return Result.success(logs);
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

    /**
     * 清空操作日志
     */
    @DeleteMapping
    public Result<Void> clean() {
        com.aries.admin.common.constant.ThreeMemberConstants.assertAuditLogProtected();
        boolean result = sysOperLogService.cleanOperLog();
        return result ? Result.success() : Result.error("清空失败");
    }

    /**
     * 导出操作日志
     */
    @PostMapping("/export")
    public Result<List<SysOperLog>> export(@RequestBody SysOperLog operLog) {
        List<SysOperLog> list = sysOperLogService.exportOperLog(operLog);
        return Result.success(list);
    }

    /**
     * 导出操作日志为Excel文件
     */
    @PostMapping("/export-excel")
    public void exportExcel(@RequestBody(required = false) SysOperLog operLog, HttpServletResponse response) {
        try {
            if (operLog == null) {
                operLog = new SysOperLog();
            }
            List<SysOperLog> list = sysOperLogService.exportOperLog(operLog);
            ExcelUtils.exportOperLogToExcel(response, list);
        } catch (Exception e) {
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }
}
