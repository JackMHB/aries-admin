package com.aries.admin.module.system.controller;

import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysHelpDoc;
import com.aries.admin.module.system.entity.SysHelpDocCatalog;
import com.aries.admin.module.system.service.SysHelpDocService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 帮助文档浏览端（借鉴 SmartAdmin helpdoc user-view）：全员可用，仅要求登录。
 * 不加 @PermissionModule（权限切面对无注解 Controller 直接放行，仅校验登录）。
 *
 * @author aries
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/help-docs")
public class SysHelpDocViewController {

    private final SysHelpDocService helpDocService;

    /** 目录树 */
    @GetMapping("/catalogs/tree")
    public Result<List<SysHelpDocCatalog>> catalogTree() {
        return Result.success(helpDocService.catalogTree());
    }

    /** 文档列表（按目录） */
    @GetMapping
    public Result<List<SysHelpDoc>> list(@RequestParam(required = false) Long catalogId) {
        return Result.success(helpDocService.listByCatalog(catalogId));
    }

    /** 浏览文档：PV/UV 计数并返回正文 */
    @GetMapping("/{id}/view")
    public Result<SysHelpDoc> view(@PathVariable Long id) {
        return Result.success(helpDocService.view(id));
    }
}
