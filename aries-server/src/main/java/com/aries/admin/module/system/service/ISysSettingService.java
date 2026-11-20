package com.aries.admin.module.system.service;

import com.aries.admin.module.system.dto.SysSettingDTO;

import java.util.Map;

/**
 * 系统配置（完整分组）Service
 */
public interface ISysSettingService {

    SysSettingDTO getAll();

    /** 公开配置（站点+水印，不含密钥） */
    Map<String, Object> getPublic();

    void saveAll(SysSettingDTO setting);

    void saveGroup(String group, Map<String, String> values);

    String getValue(String key);

    boolean isSignEnabled();

    boolean isEncryptEnabled();

    String getSignSecret();

    int getSignExpireSeconds();

    String getSm4Key();

    boolean isLoginCaptchaEnabled();

    boolean isLoginRememberMeEnabled();

    boolean isLoginSingleDevice();

    int getLoginMaxRetry();

    int getLoginLockMinutes();

    /** 近 N 次密码不可重复（sys.password.notAllowRepeatTimes，默认 3，<1 不校验） */
    int getNotAllowRepeatTimes();

    /** 会话无操作冻结分钟（sys.security.activeTimeoutMinutes，默认 -1 不限制） */
    int getActiveTimeoutMinutes();

    /** 三级等保配置聚合读取（借鉴 SmartAdmin Level3ProtectConfig） */
    com.aries.admin.module.system.dto.Level3ProtectForm getLevel3Protect();

    /** 三级等保配置保存（逐键 upsert + 刷缓存 + 会话超时动态生效） */
    void saveLevel3Protect(com.aries.admin.module.system.dto.Level3ProtectForm form);

    boolean isRegisterEnabled();

    boolean isRegisterCaptchaEnabled();

    boolean isRegisterNeedEmail();
}
