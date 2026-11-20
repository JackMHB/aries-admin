package com.aries.admin.module.system.service.impl;

import com.aries.admin.module.system.dto.SysSettingDTO;
import com.aries.admin.module.system.entity.SysConfig;
import com.aries.admin.module.system.service.ISysConfigService;
import com.aries.admin.module.system.service.ISysSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 系统配置 Service：基于 sys_config 键值存储
 */
@Service
@RequiredArgsConstructor
public class SysSettingServiceImpl implements ISysSettingService {

    private static final Set<String> GROUPS = Set.of(
            "site", "watermark", "security", "register", "login", "password",
            "email", "sms", "push", "oauth", "pay", "mini", "mp"
    );

    private static final String[] ALL_KEYS = {
            "sys.site.name", "sys.site.description", "sys.site.logo", "sys.site.copyright", "sys.site.icp",
            "sys.watermark.enabled", "sys.watermark.contentType", "sys.watermark.text", "sys.watermark.opacity",
            "sys.register.enabled", "sys.register.needCaptcha", "sys.register.needEmail",
            "sys.register.defaultRole", "sys.register.agreement",
            "sys.login.captchaEnabled", "sys.login.captchaType", "sys.login.maxRetry",
            "sys.login.lockMinutes", "sys.login.singleDevice", "sys.login.rememberMe",
            "sys.password.minLength", "sys.password.maxLength", "sys.password.requireUpper",
            "sys.password.requireLower", "sys.password.requireDigit", "sys.password.requireSpecial",
            "sys.password.expireDays", "sys.password.initPassword", "sys.password.forceChange",
            "sys.email.enabled", "sys.email.host", "sys.email.port", "sys.email.ssl",
            "sys.email.username", "sys.email.password", "sys.email.from", "sys.email.fromName",
            "sys.email.templateRegister", "sys.email.templateResetPwd", "sys.email.templateCaptcha",
            "sys.sms.enabled", "sys.sms.provider", "sys.sms.accessKey", "sys.sms.secretKey",
            "sys.sms.signName", "sys.sms.templateCode", "sys.sms.region",
            "sys.push.enabled", "sys.push.provider", "sys.push.appKey", "sys.push.appSecret",
            "sys.oauth.wechatEnabled", "sys.oauth.wechatAppId", "sys.oauth.wechatAppSecret",
            "sys.oauth.qqEnabled", "sys.oauth.qqAppId", "sys.oauth.qqAppSecret",
            "sys.oauth.githubEnabled", "sys.oauth.githubClientId", "sys.oauth.githubClientSecret",
            "sys.pay.wechatEnabled", "sys.pay.wechatMchId", "sys.pay.wechatApiKey", "sys.pay.wechatNotifyUrl",
            "sys.pay.alipayEnabled", "sys.pay.alipayAppId", "sys.pay.alipayPrivateKey",
            "sys.pay.alipayPublicKey", "sys.pay.alipayNotifyUrl",
            "sys.security.signEnabled", "sys.security.signSecret", "sys.security.signExpireSeconds",
            "sys.security.encryptEnabled", "sys.security.sm4Key", "sys.security.encryptAlgorithm", "sys.security.disableDevtoolEnabled",
            "sys.mini.enabled", "sys.mini.appId", "sys.mini.appSecret",
            "sys.mp.enabled", "sys.mp.appId", "sys.mp.appSecret", "sys.mp.token", "sys.mp.aesKey"
    };

    private final ISysConfigService configService;

    @Override
    public SysSettingDTO getAll() {
        return SysSettingDTO.fromConfigMap(loadMap());
    }

    @Override
    public Map<String, Object> getPublic() {
        SysSettingDTO dto = getAll();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("siteName", dto.getSiteName());
        map.put("siteDescription", dto.getSiteDescription());
        map.put("siteLogo", dto.getSiteLogo());
        map.put("copyright", dto.getCopyright());
        map.put("siteIcp", dto.getSiteIcp());
        map.put("watermarkEnabled", dto.getWatermarkEnabled());
        map.put("watermarkContentType", dto.getWatermarkContentType());
        map.put("watermarkText", dto.getWatermarkText());
        map.put("watermarkOpacity", dto.getWatermarkOpacity());
        map.put("loginCaptchaEnabled", dto.getLoginCaptchaEnabled());
        map.put("loginCaptchaType", dto.getLoginCaptchaType());
        map.put("loginRememberMe", dto.getLoginRememberMe());
        map.put("registerEnabled", dto.getRegisterEnabled());
        map.put("registerNeedCaptcha", dto.getRegisterNeedCaptcha());
        map.put("registerNeedEmail", dto.getRegisterNeedEmail());
        map.put("registerAgreement", dto.getRegisterAgreement());
        map.put("signEnabled", dto.getSignEnabled());
        map.put("encryptEnabled", dto.getEncryptEnabled());
        map.put("disableDevtoolEnabled", dto.getDisableDevtoolEnabled());
        map.put("miniEnabled", dto.getMiniEnabled());
        map.put("mpEnabled", dto.getMpEnabled());
        map.put("oauthWechatEnabled", dto.getOauthWechatEnabled());
        map.put("oauthQqEnabled", dto.getOauthQqEnabled());
        map.put("oauthGithubEnabled", dto.getOauthGithubEnabled());
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAll(SysSettingDTO setting) {
        Map<String, String> map = setting.toConfigMap();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            upsert(entry.getKey(), entry.getValue());
        }
        configService.refreshCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveGroup(String group, Map<String, String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        if (!GROUPS.contains(group)) {
            throw new IllegalArgumentException("不支持的配置分组: " + group);
        }
        // 站点页同时可保存水印
        if ("site".equals(group)) {
            saveWithPrefixes(values);
            configService.refreshCache();
            return;
        }
        // 邮件页同时可保存模板字段
        String prefix = "sys." + group + ".";
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith(prefix) && !key.startsWith("sys.")) {
                key = prefix + key;
            }
            upsert(key, entry.getValue());
        }
        configService.refreshCache();
    }

    private void saveWithPrefixes(Map<String, String> values) {
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith("sys.")) {
                key = mapSitePayloadKey(key);
            }
            upsert(key, entry.getValue());
        }
    }

    /**
     * 站点页 payload 短键映射
     */
    private String mapSitePayloadKey(String key) {
        return switch (key) {
            case "name", "siteName" -> "sys.site.name";
            case "description", "siteDescription" -> "sys.site.description";
            case "logo", "siteLogo" -> "sys.site.logo";
            case "copyright" -> "sys.site.copyright";
            case "icp", "siteIcp" -> "sys.site.icp";
            case "enabled", "watermarkEnabled" -> "sys.watermark.enabled";
            case "contentType", "watermarkContentType" -> "sys.watermark.contentType";
            case "text", "watermarkText" -> "sys.watermark.text";
            case "opacity", "watermarkOpacity" -> "sys.watermark.opacity";
            default -> key.startsWith("sys.") ? key : "sys.site." + key;
        };
    }

    @Override
    public String getValue(String key) {
        String value = configService.getConfigValueByKey(key);
        return value != null ? value : "";
    }

    @Override
    public boolean isSignEnabled() {
        String v = getValue("sys.security.signEnabled");
        return "1".equals(v) || "true".equalsIgnoreCase(v);
    }

    @Override
    public boolean isEncryptEnabled() {
        String v = getValue("sys.security.encryptEnabled");
        return "1".equals(v) || "true".equalsIgnoreCase(v);
    }

    @Override
    public String getSignSecret() {
        String v = getValue("sys.security.signSecret");
        return StringUtils.hasText(v) ? v : "aries-sign-secret";
    }

    @Override
    public int getSignExpireSeconds() {
        try {
            return Integer.parseInt(getValue("sys.security.signExpireSeconds"));
        } catch (Exception e) {
            return 300;
        }
    }

    @Override
    public String getSm4Key() {
        String v = getValue("sys.security.sm4Key");
        return StringUtils.hasText(v) ? v : "0123456789abcdeF";
    }

    @Override
    public boolean isLoginCaptchaEnabled() {
        return bool(getValue("sys.login.captchaEnabled"), true);
    }

    @Override
    public boolean isLoginRememberMeEnabled() {
        return bool(getValue("sys.login.rememberMe"), true);
    }

    @Override
    public boolean isLoginSingleDevice() {
        return bool(getValue("sys.login.singleDevice"), false);
    }

    @Override
    public int getLoginMaxRetry() {
        return integer(getValue("sys.login.maxRetry"), 5);
    }

    @Override
    public int getNotAllowRepeatTimes() {
        return integer(getValue("sys.password.notAllowRepeatTimes"), 3);
    }

    @Override
    public int getActiveTimeoutMinutes() {
        return integer(getValue("sys.security.activeTimeoutMinutes"), -1);
    }

    @Override
    public com.aries.admin.module.system.dto.Level3ProtectForm getLevel3Protect() {
        com.aries.admin.module.system.dto.Level3ProtectForm form = new com.aries.admin.module.system.dto.Level3ProtectForm();
        form.setLoginFailMaxTimes(integer(getValue("sys.login.maxRetry"), 5));
        form.setLoginFailLockMinutes(integer(getValue("sys.login.lockMinutes"), 10));
        form.setActiveTimeoutMinutes(integer(getValue("sys.security.activeTimeoutMinutes"), -1));
        form.setTwoFactorEnabled(bool(getValue("sys.security.twoFactorEnabled"), false));
        form.setPasswordMinLength(integer(getValue("sys.password.minLength"), 6));
        form.setRegularChangePasswordMonths(integer(getValue("sys.password.expireDays"), 0) / 30);
        form.setNotAllowRepeatTimes(integer(getValue("sys.password.notAllowRepeatTimes"), 3));
        return form;
    }

    @Override
    public void saveLevel3Protect(com.aries.admin.module.system.dto.Level3ProtectForm form) {
        upsert("sys.login.maxRetry", String.valueOf(form.getLoginFailMaxTimes()));
        upsert("sys.login.lockMinutes", String.valueOf(form.getLoginFailLockMinutes()));
        upsert("sys.security.activeTimeoutMinutes", String.valueOf(form.getActiveTimeoutMinutes()));
        upsert("sys.security.twoFactorEnabled", Boolean.TRUE.equals(form.getTwoFactorEnabled()) ? "1" : "0");
        upsert("sys.password.minLength", String.valueOf(form.getPasswordMinLength()));
        upsert("sys.password.expireDays", String.valueOf(form.getRegularChangePasswordMonths() * 30));
        upsert("sys.password.notAllowRepeatTimes", String.valueOf(form.getNotAllowRepeatTimes()));
        configService.refreshCache();
        applyActiveTimeout(form.getActiveTimeoutMinutes());
    }

    private void applyActiveTimeout(Integer minutes) {
        try {
            long seconds = (minutes == null || minutes < 0) ? -1 : minutes * 60L;
            cn.dev33.satoken.stp.StpUtil.getStpLogic().getConfigOrGlobal().setActiveTimeout(seconds);
        } catch (Exception e) {
            // Sa-Token 未初始化完成时忽略（启动早期不调用）
        }
    }

    @Override
    public int getLoginLockMinutes() {
        return integer(getValue("sys.login.lockMinutes"), 10);
    }

    @Override
    public boolean isRegisterEnabled() {
        return bool(getValue("sys.register.enabled"), false);
    }

    @Override
    public boolean isRegisterCaptchaEnabled() {
        return bool(getValue("sys.register.needCaptcha"), true);
    }

    @Override
    public boolean isRegisterNeedEmail() {
        return bool(getValue("sys.register.needEmail"), false);
    }

    private boolean bool(String value, boolean defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        return "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    private int integer(String value, int defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private Map<String, String> loadMap() {
        Map<String, String> map = new HashMap<>();
        for (String key : ALL_KEYS) {
            String value = configService.getConfigValueByKey(key);
            if (value != null) {
                map.put(key, value);
            }
        }
        return map;
    }

    private void upsert(String key, String value) {
        if (value == null) {
            return;
        }
        SysConfig exist = configService.selectByConfigKey(key);
        if (exist == null) {
            SysConfig config = new SysConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setConfigName(key);
            config.setConfigType("Y");
            config.setRemark("系统配置");
            configService.insertConfig(config);
        } else {
            configService.updateConfigValueByKey(key, value);
        }
    }
}
