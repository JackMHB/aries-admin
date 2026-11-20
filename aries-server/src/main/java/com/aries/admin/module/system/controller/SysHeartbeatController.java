package com.aries.admin.module.system.controller;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.entity.SysHeartbeatRecord;
import com.aries.admin.module.system.mapper.SysHeartbeatRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 应用心跳监控（借鉴 SmartAdmin heart-beat）：心跳记录查询。
 * 数据由 HeartbeatManager 独立线程周期上报，页面用第一行（最新心跳）展示存活状态。
 *
 * @author aries
 */
@PermissionModule("system:heartbeat")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/system/heartbeats")
public class SysHeartbeatController {

    private final SysHeartbeatRecordMapper heartbeatRecordMapper;

    @GetMapping("/page")
    public Result<Page<SysHeartbeatRecord>> pageList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(heartbeatRecordMapper.selectPage(
                Page.of(current, size),
                new LambdaQueryWrapper<SysHeartbeatRecord>().orderByDesc(SysHeartbeatRecord::getHeartBeatTime)));
    }
}
