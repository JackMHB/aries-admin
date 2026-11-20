package com.aries.admin.module.system.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 系统配置（全部分组）
 */
@Data
public class SysSettingDTO {

    // ========== 站点 ==========
    private String siteName;
    private String siteDescription;
    private String siteLogo;
    private String copyright;
    private String siteIcp;

    // ========== 水印 ==========
    private Boolean watermarkEnabled;
    private String watermarkContentType;
    private String watermarkText;
    private Integer watermarkOpacity;

    // ========== 注册 ==========
    private Boolean registerEnabled;
    private Boolean registerNeedCaptcha;
    private Boolean registerNeedEmail;
    private String registerDefaultRole;
    private String registerAgreement;

    // ========== 登录 ==========
    private Boolean loginCaptchaEnabled;
    private String loginCaptchaType;
    private Integer loginMaxRetry;
    private Integer loginLockMinutes;
    private Boolean loginSingleDevice;
    private Boolean loginRememberMe;

    // ========== 密码 ==========
    private Integer passwordMinLength;
    private Integer passwordMaxLength;
    private Boolean passwordRequireUpper;
    private Boolean passwordRequireLower;
    private Boolean passwordRequireDigit;
    private Boolean passwordRequireSpecial;
    private Integer passwordExpireDays;
    private String passwordInitPassword;
    private Boolean passwordForceChange;

    // ========== 邮件 ==========
    private Boolean emailEnabled;
    private String emailHost;
    private Integer emailPort;
    private Boolean emailSsl;
    private String emailUsername;
    private String emailPassword;
    private String emailFrom;
    private String emailFromName;
    private String emailTemplateRegister;
    private String emailTemplateResetPwd;
    private String emailTemplateCaptcha;

    // ========== 短信 ==========
    private Boolean smsEnabled;
    private String smsProvider;
    private String smsAccessKey;
    private String smsSecretKey;
    private String smsSignName;
    private String smsTemplateCode;
    private String smsRegion;

    // ========== 推送 ==========
    private Boolean pushEnabled;
    private String pushProvider;
    private String pushAppKey;
    private String pushAppSecret;

    // ========== 第三方登录 ==========
    private Boolean oauthWechatEnabled;
    private String oauthWechatAppId;
    private String oauthWechatAppSecret;
    private Boolean oauthQqEnabled;
    private String oauthQqAppId;
    private String oauthQqAppSecret;
    private Boolean oauthGithubEnabled;
    private String oauthGithubClientId;
    private String oauthGithubClientSecret;

    // ========== 支付 ==========
    private Boolean payWechatEnabled;
    private String payWechatMchId;
    private String payWechatApiKey;
    private String payWechatNotifyUrl;
    private Boolean payAlipayEnabled;
    private String payAlipayAppId;
    private String payAlipayPrivateKey;
    private String payAlipayPublicKey;
    private String payAlipayNotifyUrl;

    // ========== 安全 ==========
    private Boolean signEnabled;
    private String signSecret;
    private Integer signExpireSeconds;
    private Boolean encryptEnabled;
    private String sm4Key;
    private String encryptAlgorithm;
    private Boolean disableDevtoolEnabled;

    // ========== 小程序 ==========
    private Boolean miniEnabled;
    private String miniAppId;
    private String miniAppSecret;

    // ========== 公众号 ==========
    private Boolean mpEnabled;
    private String mpAppId;
    private String mpAppSecret;
    private String mpToken;
    private String mpAesKey;

    public Map<String, String> toConfigMap() {
        Map<String, String> map = new HashMap<>();
        put(map, "sys.site.name", siteName);
        put(map, "sys.site.description", siteDescription);
        put(map, "sys.site.logo", siteLogo);
        put(map, "sys.site.copyright", copyright);
        put(map, "sys.site.icp", siteIcp);

        put(map, "sys.watermark.enabled", boolToStr(watermarkEnabled));
        put(map, "sys.watermark.contentType", watermarkContentType);
        put(map, "sys.watermark.text", watermarkText);
        put(map, "sys.watermark.opacity", intToStr(watermarkOpacity));

        put(map, "sys.register.enabled", boolToStr(registerEnabled));
        put(map, "sys.register.needCaptcha", boolToStr(registerNeedCaptcha));
        put(map, "sys.register.needEmail", boolToStr(registerNeedEmail));
        put(map, "sys.register.defaultRole", registerDefaultRole);
        put(map, "sys.register.agreement", registerAgreement);

        put(map, "sys.login.captchaEnabled", boolToStr(loginCaptchaEnabled));
        put(map, "sys.login.captchaType", loginCaptchaType);
        put(map, "sys.login.maxRetry", intToStr(loginMaxRetry));
        put(map, "sys.login.lockMinutes", intToStr(loginLockMinutes));
        put(map, "sys.login.singleDevice", boolToStr(loginSingleDevice));
        put(map, "sys.login.rememberMe", boolToStr(loginRememberMe));

        put(map, "sys.password.minLength", intToStr(passwordMinLength));
        put(map, "sys.password.maxLength", intToStr(passwordMaxLength));
        put(map, "sys.password.requireUpper", boolToStr(passwordRequireUpper));
        put(map, "sys.password.requireLower", boolToStr(passwordRequireLower));
        put(map, "sys.password.requireDigit", boolToStr(passwordRequireDigit));
        put(map, "sys.password.requireSpecial", boolToStr(passwordRequireSpecial));
        put(map, "sys.password.expireDays", intToStr(passwordExpireDays));
        put(map, "sys.password.initPassword", passwordInitPassword);
        put(map, "sys.password.forceChange", boolToStr(passwordForceChange));

        put(map, "sys.email.enabled", boolToStr(emailEnabled));
        put(map, "sys.email.host", emailHost);
        put(map, "sys.email.port", intToStr(emailPort));
        put(map, "sys.email.ssl", boolToStr(emailSsl));
        put(map, "sys.email.username", emailUsername);
        put(map, "sys.email.password", emailPassword);
        put(map, "sys.email.from", emailFrom);
        put(map, "sys.email.fromName", emailFromName);
        put(map, "sys.email.templateRegister", emailTemplateRegister);
        put(map, "sys.email.templateResetPwd", emailTemplateResetPwd);
        put(map, "sys.email.templateCaptcha", emailTemplateCaptcha);

        put(map, "sys.sms.enabled", boolToStr(smsEnabled));
        put(map, "sys.sms.provider", smsProvider);
        put(map, "sys.sms.accessKey", smsAccessKey);
        put(map, "sys.sms.secretKey", smsSecretKey);
        put(map, "sys.sms.signName", smsSignName);
        put(map, "sys.sms.templateCode", smsTemplateCode);
        put(map, "sys.sms.region", smsRegion);

        put(map, "sys.push.enabled", boolToStr(pushEnabled));
        put(map, "sys.push.provider", pushProvider);
        put(map, "sys.push.appKey", pushAppKey);
        put(map, "sys.push.appSecret", pushAppSecret);

        put(map, "sys.oauth.wechatEnabled", boolToStr(oauthWechatEnabled));
        put(map, "sys.oauth.wechatAppId", oauthWechatAppId);
        put(map, "sys.oauth.wechatAppSecret", oauthWechatAppSecret);
        put(map, "sys.oauth.qqEnabled", boolToStr(oauthQqEnabled));
        put(map, "sys.oauth.qqAppId", oauthQqAppId);
        put(map, "sys.oauth.qqAppSecret", oauthQqAppSecret);
        put(map, "sys.oauth.githubEnabled", boolToStr(oauthGithubEnabled));
        put(map, "sys.oauth.githubClientId", oauthGithubClientId);
        put(map, "sys.oauth.githubClientSecret", oauthGithubClientSecret);

        put(map, "sys.pay.wechatEnabled", boolToStr(payWechatEnabled));
        put(map, "sys.pay.wechatMchId", payWechatMchId);
        put(map, "sys.pay.wechatApiKey", payWechatApiKey);
        put(map, "sys.pay.wechatNotifyUrl", payWechatNotifyUrl);
        put(map, "sys.pay.alipayEnabled", boolToStr(payAlipayEnabled));
        put(map, "sys.pay.alipayAppId", payAlipayAppId);
        put(map, "sys.pay.alipayPrivateKey", payAlipayPrivateKey);
        put(map, "sys.pay.alipayPublicKey", payAlipayPublicKey);
        put(map, "sys.pay.alipayNotifyUrl", payAlipayNotifyUrl);

        put(map, "sys.security.signEnabled", boolToStr(signEnabled));
        put(map, "sys.security.signSecret", signSecret);
        put(map, "sys.security.signExpireSeconds", intToStr(signExpireSeconds));
        put(map, "sys.security.encryptEnabled", boolToStr(encryptEnabled));
        put(map, "sys.security.sm4Key", sm4Key);
        put(map, "sys.security.encryptAlgorithm", encryptAlgorithm);
        put(map, "sys.security.disableDevtoolEnabled", boolToStr(disableDevtoolEnabled));

        put(map, "sys.mini.enabled", boolToStr(miniEnabled));
        put(map, "sys.mini.appId", miniAppId);
        put(map, "sys.mini.appSecret", miniAppSecret);

        put(map, "sys.mp.enabled", boolToStr(mpEnabled));
        put(map, "sys.mp.appId", mpAppId);
        put(map, "sys.mp.appSecret", mpAppSecret);
        put(map, "sys.mp.token", mpToken);
        put(map, "sys.mp.aesKey", mpAesKey);
        return map;
    }

    public static SysSettingDTO fromConfigMap(Map<String, String> map) {
        SysSettingDTO dto = new SysSettingDTO();
        dto.setSiteName(get(map, "sys.site.name", "Aries-Admin"));
        dto.setSiteDescription(get(map, "sys.site.description", "现代化企业级管理系统"));
        dto.setSiteLogo(get(map, "sys.site.logo", ""));
        dto.setCopyright(get(map, "sys.site.copyright", "版权所有 © 成都火星网络科技有限公司 2025-2030"));
        dto.setSiteIcp(get(map, "sys.site.icp", ""));

        dto.setWatermarkEnabled(bool(map, "sys.watermark.enabled", false));
        dto.setWatermarkContentType(get(map, "sys.watermark.contentType", "username"));
        dto.setWatermarkText(get(map, "sys.watermark.text", "AriesAdmin"));
        dto.setWatermarkOpacity(integer(map, "sys.watermark.opacity", 5));

        dto.setRegisterEnabled(bool(map, "sys.register.enabled", false));
        dto.setRegisterNeedCaptcha(bool(map, "sys.register.needCaptcha", true));
        dto.setRegisterNeedEmail(bool(map, "sys.register.needEmail", false));
        dto.setRegisterDefaultRole(get(map, "sys.register.defaultRole", "user"));
        dto.setRegisterAgreement(get(map, "sys.register.agreement", ""));

        dto.setLoginCaptchaEnabled(bool(map, "sys.login.captchaEnabled", true));
        dto.setLoginCaptchaType(get(map, "sys.login.captchaType", "image"));
        dto.setLoginMaxRetry(integer(map, "sys.login.maxRetry", 5));
        dto.setLoginLockMinutes(integer(map, "sys.login.lockMinutes", 10));
        dto.setLoginSingleDevice(bool(map, "sys.login.singleDevice", false));
        dto.setLoginRememberMe(bool(map, "sys.login.rememberMe", true));

        dto.setPasswordMinLength(integer(map, "sys.password.minLength", 6));
        dto.setPasswordMaxLength(integer(map, "sys.password.maxLength", 20));
        dto.setPasswordRequireUpper(bool(map, "sys.password.requireUpper", false));
        dto.setPasswordRequireLower(bool(map, "sys.password.requireLower", false));
        dto.setPasswordRequireDigit(bool(map, "sys.password.requireDigit", true));
        dto.setPasswordRequireSpecial(bool(map, "sys.password.requireSpecial", false));
        dto.setPasswordExpireDays(integer(map, "sys.password.expireDays", 0));
        dto.setPasswordInitPassword(get(map, "sys.password.initPassword", "123456"));
        dto.setPasswordForceChange(bool(map, "sys.password.forceChange", false));

        dto.setEmailEnabled(bool(map, "sys.email.enabled", false));
        dto.setEmailHost(get(map, "sys.email.host", ""));
        dto.setEmailPort(integer(map, "sys.email.port", 465));
        dto.setEmailSsl(bool(map, "sys.email.ssl", true));
        dto.setEmailUsername(get(map, "sys.email.username", ""));
        dto.setEmailPassword(get(map, "sys.email.password", ""));
        dto.setEmailFrom(get(map, "sys.email.from", ""));
        dto.setEmailFromName(get(map, "sys.email.fromName", "AriesAdmin"));
        dto.setEmailTemplateRegister(get(map, "sys.email.templateRegister",
                "欢迎注册 ${siteName}，您的账号：${username}"));
        dto.setEmailTemplateResetPwd(get(map, "sys.email.templateResetPwd",
                "您正在重置密码，验证码：${code}，${expire}分钟内有效"));
        dto.setEmailTemplateCaptcha(get(map, "sys.email.templateCaptcha",
                "您的验证码：${code}，${expire}分钟内有效，请勿泄露"));

        dto.setSmsEnabled(bool(map, "sys.sms.enabled", false));
        dto.setSmsProvider(get(map, "sys.sms.provider", "aliyun"));
        dto.setSmsAccessKey(get(map, "sys.sms.accessKey", ""));
        dto.setSmsSecretKey(get(map, "sys.sms.secretKey", ""));
        dto.setSmsSignName(get(map, "sys.sms.signName", ""));
        dto.setSmsTemplateCode(get(map, "sys.sms.templateCode", ""));
        dto.setSmsRegion(get(map, "sys.sms.region", "cn-hangzhou"));

        dto.setPushEnabled(bool(map, "sys.push.enabled", false));
        dto.setPushProvider(get(map, "sys.push.provider", ""));
        dto.setPushAppKey(get(map, "sys.push.appKey", ""));
        dto.setPushAppSecret(get(map, "sys.push.appSecret", ""));

        dto.setOauthWechatEnabled(bool(map, "sys.oauth.wechatEnabled", false));
        dto.setOauthWechatAppId(get(map, "sys.oauth.wechatAppId", ""));
        dto.setOauthWechatAppSecret(get(map, "sys.oauth.wechatAppSecret", ""));
        dto.setOauthQqEnabled(bool(map, "sys.oauth.qqEnabled", false));
        dto.setOauthQqAppId(get(map, "sys.oauth.qqAppId", ""));
        dto.setOauthQqAppSecret(get(map, "sys.oauth.qqAppSecret", ""));
        dto.setOauthGithubEnabled(bool(map, "sys.oauth.githubEnabled", false));
        dto.setOauthGithubClientId(get(map, "sys.oauth.githubClientId", ""));
        dto.setOauthGithubClientSecret(get(map, "sys.oauth.githubClientSecret", ""));

        dto.setPayWechatEnabled(bool(map, "sys.pay.wechatEnabled", false));
        dto.setPayWechatMchId(get(map, "sys.pay.wechatMchId", ""));
        dto.setPayWechatApiKey(get(map, "sys.pay.wechatApiKey", ""));
        dto.setPayWechatNotifyUrl(get(map, "sys.pay.wechatNotifyUrl", ""));
        dto.setPayAlipayEnabled(bool(map, "sys.pay.alipayEnabled", false));
        dto.setPayAlipayAppId(get(map, "sys.pay.alipayAppId", ""));
        dto.setPayAlipayPrivateKey(get(map, "sys.pay.alipayPrivateKey", ""));
        dto.setPayAlipayPublicKey(get(map, "sys.pay.alipayPublicKey", ""));
        dto.setPayAlipayNotifyUrl(get(map, "sys.pay.alipayNotifyUrl", ""));

        dto.setSignEnabled(bool(map, "sys.security.signEnabled", false));
        dto.setSignSecret(get(map, "sys.security.signSecret", "aries-sign-secret"));
        dto.setSignExpireSeconds(integer(map, "sys.security.signExpireSeconds", 300));
        dto.setEncryptEnabled(bool(map, "sys.security.encryptEnabled", false));
        dto.setSm4Key(get(map, "sys.security.sm4Key", "0123456789abcdeF"));
        dto.setEncryptAlgorithm(get(map, "sys.security.encryptAlgorithm", "aes"));
        dto.setDisableDevtoolEnabled(bool(map, "sys.security.disableDevtoolEnabled", false));

        dto.setMiniEnabled(bool(map, "sys.mini.enabled", false));
        dto.setMiniAppId(get(map, "sys.mini.appId", ""));
        dto.setMiniAppSecret(get(map, "sys.mini.appSecret", ""));

        dto.setMpEnabled(bool(map, "sys.mp.enabled", false));
        dto.setMpAppId(get(map, "sys.mp.appId", ""));
        dto.setMpAppSecret(get(map, "sys.mp.appSecret", ""));
        dto.setMpToken(get(map, "sys.mp.token", ""));
        dto.setMpAesKey(get(map, "sys.mp.aesKey", ""));
        return dto;
    }

    private static void put(Map<String, String> map, String key, String value) {
        if (value != null) {
            map.put(key, value);
        }
    }

    private static String boolToStr(Boolean value) {
        if (value == null) {
            return null;
        }
        return Boolean.TRUE.equals(value) ? "1" : "0";
    }

    private static String intToStr(Integer value) {
        return value == null ? null : String.valueOf(value);
    }

    private static String get(Map<String, String> map, String key, String def) {
        String v = map.get(key);
        return v != null ? v : def;
    }

    private static boolean bool(Map<String, String> map, String key, boolean def) {
        String v = map.get(key);
        if (v == null) {
            return def;
        }
        return "1".equals(v) || "true".equalsIgnoreCase(v);
    }

    private static int integer(Map<String, String> map, String key, int def) {
        try {
            String v = map.get(key);
            return v == null || v.isBlank() ? def : Integer.parseInt(v);
        } catch (Exception e) {
            return def;
        }
    }
}
