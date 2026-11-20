package com.aries.admin.module.system.controller;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysNotice;
import com.aries.admin.module.system.service.SysNoticeService;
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
 * 站内通知管理端（借鉴 SmartAdmin notice management）。
 *
 * @author aries
 */
@PermissionModule("system:notice")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/system/notices")
public class SysNoticeManageController {

    private final SysNoticeService noticeService;

    /** 通知列表（含可见范围） */
    @GetMapping("/page")
    public Result<List<SysNotice>> pageList(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String noticeType) {
        return Result.success(noticeService.listAll(title, noticeType));
    }

    /** 保存（新增/更新，含可见范围与发布） */
    @PostMapping
    public Result<Void> save(@RequestBody SysNotice notice) {
        noticeService.saveNotice(notice);
        return Result.success("保存成功", null);
    }

    @PutMapping
    public Result<Void> update(@RequestBody SysNotice notice) {
        noticeService.saveNotice(notice);
        return Result.success("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success("删除成功", null);
    }
}
