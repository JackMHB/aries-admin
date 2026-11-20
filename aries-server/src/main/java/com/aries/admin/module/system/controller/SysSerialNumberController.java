package com.aries.admin.module.system.controller;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysSerialNumber;
import com.aries.admin.module.system.entity.SysSerialNumberRecord;
import com.aries.admin.module.system.mapper.SysSerialNumberMapper;
import com.aries.admin.module.system.service.SysSerialNumberService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 单号生成规则管理（借鉴 SmartAdmin serialnumber）：规则 CRUD + 试生成 + 业务领号接口。
 *
 * @author aries
 */
@PermissionModule("system:serialNumber")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/system/serialNumbers")
public class SysSerialNumberController {

    private final SysSerialNumberMapper serialNumberMapper;
    private final SysSerialNumberService serialNumberService;

    @GetMapping("/page")
    public Result<Page<SysSerialNumber>> pageList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String businessName) {
        return Result.success(serialNumberService.pageList(current, size, businessName));
    }

    @PostMapping
    public Result<Void> save(@RequestBody SysSerialNumber rule) {
        if (rule.getBusinessName() == null || rule.getBusinessName().isBlank()) {
            throw new BusinessException("业务名称不能为空");
        }
        Long count = serialNumberMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysSerialNumber>()
                        .eq(SysSerialNumber::getBusinessName, rule.getBusinessName()));
        if (count > 0) {
            throw new BusinessException("业务名称已存在");
        }
        rule.setLastNumber(null);
        rule.setLastTime(null);
        serialNumberMapper.insert(rule);
        return Result.success("新增成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody SysSerialNumber rule) {
        if (rule.getId() == null) {
            throw new BusinessException("缺少主键");
        }
        // 🔴 business_name 是业务代码领号的唯一钥匙（断裂即业务中断），不允许修改：
        // 前端编辑抽屉已禁用该输入框，此处为绕过前端的兜底校验
        SysSerialNumber dbRule = serialNumberMapper.selectById(rule.getId());
        if (dbRule == null) {
            throw new BusinessException("单号规则不存在");
        }
        if (rule.getBusinessName() != null && !rule.getBusinessName().equals(dbRule.getBusinessName())) {
            throw new BusinessException("业务名称不允许修改（业务代码以它领号，改名会导致取号中断）");
        }
        // 领号相关进度字段不允许通过编辑接口篡改
        rule.setBusinessName(null);
        rule.setLastNumber(null);
        rule.setLastTime(null);
        serialNumberMapper.updateById(rule);
        return Result.success("更新成功", null);
    }

    /** 试生成（不落库） */
    @GetMapping("/preview/{id}")
    public Result<String> preview(@PathVariable Long id) {
        return Result.success(serialNumberService.preview(id));
    }

    /** 业务领号（供业务方调用，事务+行锁保证并发不重号） */
    @PostMapping("/next/{businessName}")
    public Result<String> next(@PathVariable String businessName) {
        return Result.success(serialNumberService.next(businessName));
    }

    /** 留痕记录分页（按业务名称倒序） */
    @GetMapping("/records/{businessName}")
    public Result<Page<SysSerialNumberRecord>> records(
            @PathVariable String businessName,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(serialNumberService.listRecords(businessName, current, size));
    }
}
