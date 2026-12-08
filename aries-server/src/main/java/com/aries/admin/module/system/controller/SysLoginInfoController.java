package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import com.aries.admin.framework.base.controller.BaseController;
import com.aries.admin.module.system.entity.SysLoginInfo;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.util.ExcelUtils;
import com.aries.admin.module.system.service.ISysLoginInfoService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 系统登录日志Controller
 * 继承BaseController获得基础的增删改查功能
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/login-logs")
@RequiredArgsConstructor
public class SysLoginInfoController extends BaseController<SysLoginInfo, Long> {

    
    private final ISysLoginInfoService sysLoginInfoService;

    @Override
    public String permissionModule() {
        return "system:logininfor";
    }

    // 继承BaseController后自动拥有基础的增删改查功能：
    // GET    /system/logininfor/list           - 获取所有登录日志
    // GET    /system/logininfor/{id}           - 根据ID获取登录日志
    // GET    /system/logininfor/page           - 分页查询登录日志（基础功能，无条件查询）
    // GET    /system/logininfor/pageList       - 分页查询登录日志（支持条件搜索）
    // POST   /system/logininfor                - 新增登录日志
    // PUT    /system/logininfor                - 更新登录日志
    // DELETE /system/logininfor/{id}           - 删除登录日志
    // DELETE /system/logininfor/batch          - 批量删除登录日志

    /**
     * 分页查询登录日志列表（支持搜索条件）
     */
    @GetMapping
    public Result<Page<SysLoginInfo>> pageList(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "userName", required = false) String userName,
            @RequestParam(value = "ipaddr", required = false) String ipaddr,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "loginLocation", required = false) String loginLocation,
            @RequestParam(value = "logType", required = false) String logType) {

        // 构建查询条件
        SysLoginInfo queryCondition = new SysLoginInfo();
        queryCondition.setUserName(userName);
        queryCondition.setIpaddr(ipaddr);
        queryCondition.setStatus(status);
        queryCondition.setLoginLocation(loginLocation);

        // 分页查询
        Page<SysLoginInfo> page = sysLoginInfoService.selectLoginInfoPage(Page.of(current, size), queryCondition, logType);
        return Result.success(page);
    }

    /**
     * 根据用户名查询登录日志
     */
    @GetMapping("/user/{userName}")
    public Result<List<SysLoginInfo>> getByUserName(@PathVariable String userName) {
        List<SysLoginInfo> logs = sysLoginInfoService.selectByUserName(userName);
        return Result.success(logs);
    }

    /**
     * 根据状态查询登录日志
     */
    @GetMapping("/status/{status}")
    public Result<List<SysLoginInfo>> getByStatus(@PathVariable String status) {
        List<SysLoginInfo> logs = sysLoginInfoService.selectByStatus(status);
        return Result.success(logs);
    }

    /**
     * 根据IP地址查询登录日志
     */
    @GetMapping("/ip/{ipaddr}")
    public Result<List<SysLoginInfo>> getByIpaddr(@PathVariable String ipaddr) {
        List<SysLoginInfo> logs = sysLoginInfoService.selectByIpaddr(ipaddr);
        return Result.success(logs);
    }

    /**
     * 清空登录日志
     */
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
        boolean result = sysLoginInfoService.cleanLoginInfo();
        return result ? Result.success() : Result.error("清空失败");
    }

    /**
     * 导出登录日志
     */
    @PostMapping("/export")
    public Result<List<SysLoginInfo>> exportByPost(@RequestBody(required = false) SysLoginInfo loginInfo) {
        if (loginInfo == null) {
            loginInfo = new SysLoginInfo();
        }
        List<SysLoginInfo> list = sysLoginInfoService.exportLoginInfo(loginInfo);
        return Result.success(list);
    }

    /**
     * 导出登录日志为Excel文件
     */
    @PostMapping("/export-excel")
    public void exportExcel(@RequestBody(required = false) SysLoginInfo loginInfo, HttpServletResponse response) {
        try {
            if (loginInfo == null) {
                loginInfo = new SysLoginInfo();
            }
            List<SysLoginInfo> list = sysLoginInfoService.exportLoginInfo(loginInfo);
            ExcelUtils.exportLoginLogToExcel(response, list);
        } catch (Exception e) {
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }
}
