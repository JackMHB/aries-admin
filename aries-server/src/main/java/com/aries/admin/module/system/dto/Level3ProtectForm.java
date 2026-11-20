package com.aries.admin.module.system.dto;

import lombok.Data;

/**
 * 三级等保配置聚合表单（借鉴 SmartAdmin Level3ProtectConfigForm）：
 * 值分散存储在 sys_config 的 login/password/security 三组既有键中（等保页聚合读写），
 * 部分为本轮新增键（activeTimeoutMinutes/twoFactorEnabled/notAllowRepeatTimes）。
 *
 * @author aries
 */
@Data
public class Level3ProtectForm {

    /** 连续登录失败次数则锁定（-1/0 不限制）——复用 sys.login.maxRetry */
    private Integer loginFailMaxTimes;

    /** 失败锁定时长（分钟）——复用 sys.login.lockMinutes */
    private Integer loginFailLockMinutes;

    /** 会话无操作冻结（分钟，-1 不限制）——sys.security.activeTimeoutMinutes */
    private Integer activeTimeoutMinutes;

    /** 双因子登录开关（预留项：需邮件/短信验证通道）——sys.security.twoFactorEnabled */
    private Boolean twoFactorEnabled;

    /** 密码复杂度开关（展示位：实际复杂度=最小长度+requireUpper/Lower/Digit/Special 组合，键 sys.password.minLength/requireXxx） */
    private Boolean passwordComplexityEnabled;

    /** 密码最小长度——复用 sys.password.minLength */
    private Integer passwordMinLength;

    /** 定期改密间隔（月）——复用 sys.password.expireDays（存天数，页面按月展示换算） */
    private Integer regularChangePasswordMonths;

    /** 近 N 次密码不可重复——sys.password.notAllowRepeatTimes */
    private Integer notAllowRepeatTimes;
}
