package com.aries.admin.module.system.controller;

import lombok.RequiredArgsConstructor;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.annotation.OperationLog;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.entity.SysDictData;
import com.aries.admin.module.system.entity.SysDictType;
import com.aries.admin.module.system.service.ISysDictDataService;
import com.aries.admin.module.system.service.ISysDictTypeService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 字典管理控制器（整合版）
 * 统一管理字典类型和字典数据的所有操作
 *
 * @author Aries
 */
@RestController
@RequestMapping("/api/v1/system/dicts")
@PermissionModule("system:dict")
@RequiredArgsConstructor
public class SysDictController {

    
    private final ISysDictTypeService sysDictTypeService;

    
    private final ISysDictDataService sysDictDataService;

    // ==================== 字典树形数据 ====================

    /**
     * 获取字典树形数据
     */
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getDictTree() {
        List<Map<String, Object>> treeData = new ArrayList<>();

        // 获取所有字典类型
        List<SysDictType> dictTypes = sysDictTypeService.selectNormalDictTypes();

        for (SysDictType dictType : dictTypes) {
            Map<String, Object> typeNode = new HashMap<>();
            typeNode.put("key", "type-" + dictType.getId());
            typeNode.put("title", dictType.getDictName());
            typeNode.put("nodeType", "dictType");
            typeNode.put("isLeaf", false);

            // 添加字典类型的完整数据
            typeNode.put("data", dictType);

            // 获取该类型下的字典数据
            List<SysDictData> dictDataList = sysDictDataService.selectNormalDictDataByType(dictType.getDictType());

            List<Map<String, Object>> children = new ArrayList<>();
            for (SysDictData dictData : dictDataList) {
                Map<String, Object> dataNode = new HashMap<>();
                dataNode.put("key", "data-" + dictData.getId());
                dataNode.put("title", dictData.getDictLabel());
                dataNode.put("nodeType", "dictData");
                dataNode.put("isLeaf", true);

                // 添加字典数据的完整数据
                dataNode.put("data", dictData);

                children.add(dataNode);
            }

            typeNode.put("children", children);
            treeData.add(typeNode);
        }

        return Result.success(treeData);
    }

    // ==================== 字典类型管理 ====================

    /**
     * 分页查询字典类型列表
     */
    @GetMapping("/type/page")
    public Result<Page<SysDictType>> getDictTypePage(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "dictName", required = false) String dictName,
            @RequestParam(value = "dictType", required = false) String dictType,
            @RequestParam(value = "status", required = false) Integer status) {

        SysDictType queryCondition = new SysDictType();
        queryCondition.setDictName(dictName);
        queryCondition.setDictType(dictType);
        queryCondition.setStatus(status);

        Page<SysDictType> page = sysDictTypeService.selectDictTypePage(Page.of(current, size), queryCondition);
        return Result.success(page);
    }

    /**
     * 获取所有正常状态的字典类型
     */
    @GetMapping("/type/normal")
    public Result<List<SysDictType>> getNormalDictTypes() {
        List<SysDictType> dictTypes = sysDictTypeService.selectNormalDictTypes();
        return Result.success(dictTypes);
    }

    /**
     * 根据ID获取字典类型
     */
    @GetMapping("/type/{id}")
    public Result<SysDictType> getDictTypeById(@PathVariable Long id) {
        SysDictType dictType = sysDictTypeService.getDictTypeById(id);
        if (dictType != null) {
            return Result.success(dictType);
        } else {
            return Result.error("数据不存在");
        }
    }

    /**
     * 新增字典类型
     */
    @PostMapping("/type")
    @OperationLog(title = "字典管理", businessType = BusinessType.INSERT,
                  description = "新增字典类型：#{#dictType.dictName}")
    public Result<Boolean> addDictType(@RequestBody SysDictType dictType) {
        boolean success = sysDictTypeService.insertDictType(dictType);
        return Result.of(success, "新增成功", "新增失败");
    }

    /**
     * 更新字典类型
     */
    @PutMapping("/type")
    @OperationLog(title = "字典管理", businessType = BusinessType.UPDATE,
                  description = "更新字典类型：#{#dictType.dictName}")
    public Result<Boolean> updateDictType(@RequestBody SysDictType dictType) {
        boolean success = sysDictTypeService.updateDictType(dictType);
        return Result.of(success, "更新成功", "更新失败");
    }

    /**
     * 删除字典类型
     */
    @DeleteMapping("/type/{id}")
    @OperationLog(title = "字典管理", businessType = BusinessType.DELETE,
                  description = "删除字典类型，ID：#{#id}")
    public Result<Boolean> deleteDictType(@PathVariable Long id) {
        boolean success = sysDictTypeService.deleteDictTypeById(id);
        return Result.of(success, "删除成功", "删除失败");
    }

    /**
     * 批量删除字典类型
     */
    @DeleteMapping("/type/batch")
    @OperationLog(title = "字典管理", businessType = BusinessType.DELETE,
                  description = "批量删除字典类型，ID列表：#{#ids}")
    public Result<Boolean> deleteDictTypes(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        Long[] dictTypeIds = ids.toArray(new Long[0]);
        boolean success = sysDictTypeService.deleteDictTypes(dictTypeIds);
        return Result.of(success, "批量删除成功", "批量删除失败");
    }

    /**
     * 校验字典类型是否唯一
     */
    @GetMapping("/type/check-unique")
    public Result<Boolean> checkDictTypeUnique(
            @RequestParam String dictType,
            @RequestParam(required = false) Long dictTypeId) {
        boolean unique = sysDictTypeService.checkDictTypeUnique(dictType, dictTypeId);
        return Result.success(unique);
    }

    /**
     * 校验字典名称是否唯一
     */
    @GetMapping("/type/check-name-unique")
    public Result<Boolean> checkDictNameUnique(
            @RequestParam String dictName,
            @RequestParam(required = false) Long dictTypeId) {
        boolean unique = sysDictTypeService.checkDictNameUnique(dictName, dictTypeId);
        return Result.success(unique);
    }

    // ==================== 字典数据管理 ====================

    /**
     * 分页查询字典数据列表
     */
    @GetMapping("/data/page")
    public Result<Page<SysDictData>> getDictDataPage(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "dictLabel", required = false) String dictLabel,
            @RequestParam(value = "dictValue", required = false) String dictValue,
            @RequestParam(value = "dictType", required = false) String dictType,
            @RequestParam(value = "status", required = false) Integer status) {

        SysDictData queryCondition = new SysDictData();
        queryCondition.setDictLabel(dictLabel);
        queryCondition.setDictValue(dictValue);
        queryCondition.setDictType(dictType);
        queryCondition.setStatus(status);

        Page<SysDictData> page = sysDictDataService.selectDictDataPage(Page.of(current, size), queryCondition);
        return Result.success(page);
    }

    /**
     * 根据字典类型查询字典数据
     */
    @GetMapping("/data/type/{dictType}")
    public Result<List<SysDictData>> getDictDataByType(@PathVariable String dictType) {
        List<SysDictData> list = sysDictDataService.selectByDictType(dictType);
        return Result.success(list);
    }

    /**
     * 根据字典类型查询正常状态的字典数据
     */
    @GetMapping("/data/type/{dictType}/normal")
    public Result<List<SysDictData>> getNormalDictDataByType(@PathVariable String dictType) {
        List<SysDictData> list = sysDictDataService.selectNormalDictDataByType(dictType);
        return Result.success(list);
    }

    /**
     * 根据ID获取字典数据
     */
    @GetMapping("/data/{id}")
    public Result<SysDictData> getDictDataById(@PathVariable Long id) {
        SysDictData dictData = sysDictDataService.getDictDataById(id);
        if (dictData != null) {
            return Result.success(dictData);
        } else {
            return Result.error("数据不存在");
        }
    }

    /**
     * 新增字典数据
     */
    @PostMapping("/data")
    @OperationLog(title = "字典管理", businessType = BusinessType.INSERT,
                  description = "新增字典数据：#{#dictData.dictLabel}")
    public Result<Boolean> addDictData(@RequestBody SysDictData dictData) {
        boolean success = sysDictDataService.insertDictData(dictData);
        return Result.of(success, "新增成功", "新增失败");
    }

    /**
     * 更新字典数据
     */
    @PutMapping("/data")
    @OperationLog(title = "字典管理", businessType = BusinessType.UPDATE,
                  description = "更新字典数据：#{#dictData.dictLabel}")
    public Result<Boolean> updateDictData(@RequestBody SysDictData dictData) {
        boolean success = sysDictDataService.updateDictData(dictData);
        return Result.of(success, "更新成功", "更新失败");
    }

    /**
     * 删除字典数据
     */
    @DeleteMapping("/data/{id}")
    @OperationLog(title = "字典管理", businessType = BusinessType.DELETE,
                  description = "删除字典数据，ID：#{#id}")
    public Result<Boolean> deleteDictData(@PathVariable Long id) {
        Long[] dictDataIds = {id};
        boolean success = sysDictDataService.deleteDictData(dictDataIds);
        return Result.of(success, "删除成功", "删除失败");
    }

    /**
     * 批量删除字典数据
     */
    @DeleteMapping("/data/batch")
    @OperationLog(title = "字典管理", businessType = BusinessType.DELETE,
                  description = "批量删除字典数据，ID列表：#{#ids}")
    public Result<Boolean> deleteDictDatas(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("ID列表不能为空");
        }
        Long[] dictDataIds = ids.toArray(new Long[0]);
        boolean success = sysDictDataService.deleteDictData(dictDataIds);
        return Result.of(success, "批量删除成功", "批量删除失败");
    }

    /**
     * 校验字典值是否唯一
     */
    @GetMapping("/data/check-value-unique")
    public Result<Boolean> checkDictValueUnique(
            @RequestParam String dictType,
            @RequestParam String dictValue,
            @RequestParam(required = false) Long dictDataId) {
        boolean unique = sysDictDataService.checkDictValueUnique(dictType, dictValue, dictDataId);
        return Result.success(unique);
    }
}
