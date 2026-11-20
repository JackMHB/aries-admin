package com.aries.admin.module.system.controller;

import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysNotice;
import com.aries.admin.module.system.service.SysNoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 站内通知用户端：可见列表/未读/查看/全部已读，仅要求登录。
 * 不加 @PermissionModule（权限切面对无注解 Controller 直接放行，仅校验登录）。
 *
 * @author aries
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/my-notices")
public class SysNoticeUserController {

    private final SysNoticeService noticeService;

    /** 当前用户可见的已发布通知 */
    @GetMapping("/visible")
    public Result<List<SysNotice>> visible() {
        return Result.success(noticeService.listVisible());
    }

    /** 未读通知列表 */
    @GetMapping("/unread")
    public Result<List<SysNotice>> unread() {
        return Result.success(noticeService.listUnread());
    }

    /** 查看通知（计数 + 已读） */
    @GetMapping("/{id}/view")
    public Result<SysNotice> view(@PathVariable Long id) {
        return Result.success(noticeService.view(id));
    }

    /** 全部已读，返回处理条数 */
    @PostMapping("/read-all")
    public Result<Integer> readAll() {
        return Result.success(noticeService.markAllRead());
    }
}
