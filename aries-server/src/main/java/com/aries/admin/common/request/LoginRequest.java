package com.aries.admin.common.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求DTO
 *
 * @author aries
 * @version 1.0
 * @date 2026-06-05
 */
@Data
public class LoginRequest {

    private String loginType = "pc";

    private String username;

    private String password;

    private String confirmPassword;

    private String mobile;

    private String captcha;

    private String captchaUuid;

    private String wxCode;

    private String avatar;

    private String wxUserInfo;

    private String deviceId;

    private String pushToken;

    private Boolean rememberMe = false;

    private String clientInfo;
}
