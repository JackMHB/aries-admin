package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.service.ISysDictDataService;
import com.aries.admin.module.system.service.ISysDictTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典缓存管理Controller
 * 统一管理字典类型和字典数据的缓存
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/dicts/cache")
@PermissionModule("system:dict")
@RequiredArgsConstructor
public class SysDictCacheController {

    
    private final ISysDictTypeService sysDictTypeService;

    
    private final ISysDictDataService sysDictDataService;

    /**
     * 刷新所有字典缓存
     */
    @DeleteMapping
    public Result<String> refreshAllCache() {
        sysDictTypeService.refreshCache();
        sysDictDataService.refreshCache();
        return Result.success("所有字典缓存刷新成功");
    }

    /**
     * 刷新字典类型缓存
     */
    @DeleteMapping("/type")
    public Result<String> refreshTypeCache() {
        sysDictTypeService.refreshCache();
        return Result.success("字典类型缓存刷新成功");
    }

    /**
     * 刷新字典数据缓存
     */
    @DeleteMapping("/data")
    public Result<String> refreshDataCache() {
        sysDictDataService.refreshCache();
        return Result.success("字典数据缓存刷新成功");
    }
}
