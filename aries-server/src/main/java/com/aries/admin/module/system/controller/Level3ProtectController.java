package com.aries.admin.module.system.controller;

import com.aries.admin.common.annotation.PermissionModule;
import com.aries.admin.common.result.Result;
import com.aries.admin.module.system.dto.Level3ProtectForm;
import com.aries.admin.module.system.service.ISysSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 三级等保配置（借鉴 SmartAdmin level3protect）：登录锁定/会话超时/密码策略/双因子/留痕等
 * 等保检查项集中一处配置，保存后热生效（会话超时动态写入 Sa-Token）。
 *
 * @author aries
 */
@PermissionModule("system:level3")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/system/level3-config")
public class Level3ProtectController {

    private final ISysSettingService settingService;

    /** 聚合读取等保配置 */
    @GetMapping
    public Result<Level3ProtectForm> get() {
        return Result.success(settingService.getLevel3Protect());
    }

    /** 保存等保配置（逐键落库 + 刷缓存 + 会话超时动态生效） */
    @PutMapping
    public Result<Void> save(@RequestBody Level3ProtectForm form) {
        settingService.saveLevel3Protect(form);
        return Result.success("保存成功，相关策略已即时生效", null);
    }
}
