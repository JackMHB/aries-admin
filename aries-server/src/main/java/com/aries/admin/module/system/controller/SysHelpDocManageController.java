package com.aries.admin.module.system.controller;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysHelpDoc;
import com.aries.admin.module.system.entity.SysHelpDocCatalog;
import com.aries.admin.module.system.service.SysHelpDocService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 帮助文档管理端（借鉴 SmartAdmin helpdoc management）：目录树 + 文档 CRUD。
 *
 * @author aries
 */
@PermissionModule("system:helpDoc")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/system/help-docs")
public class SysHelpDocManageController {

    private final SysHelpDocService helpDocService;

    // ==================== 目录 ====================

    /** 目录树 */
    @GetMapping("/catalogs/tree")
    public Result<List<SysHelpDocCatalog>> catalogTree() {
        return Result.success(helpDocService.catalogTree());
    }

    @PostMapping("/catalogs")
    public Result<Void> saveCatalog(@RequestBody SysHelpDocCatalog catalog) {
        helpDocService.saveCatalog(catalog);
        return Result.success("保存成功", null);
    }

    @DeleteMapping("/catalogs/{id}")
    public Result<Void> deleteCatalog(@PathVariable Long id) {
        try {
            helpDocService.deleteCatalog(id);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage());
        }
        return Result.success("删除成功", null);
    }

    // ==================== 文档 ====================

    /** 文档列表（按目录） */
    @GetMapping("/page")
    public Result<List<SysHelpDoc>> pageList(
            @RequestParam(required = false) Long catalogId) {
        return Result.success(helpDocService.listByCatalog(catalogId));
    }

    @PostMapping
    public Result<Void> save(@RequestBody SysHelpDoc doc) {
        helpDocService.saveDoc(doc);
        return Result.success("保存成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody SysHelpDoc doc) {
        helpDocService.saveDoc(doc);
        return Result.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        helpDocService.deleteDoc(id);
        return Result.success("删除成功", null);
    }
}
