package com.aries.admin.common.request;

import lombok.Data;

/**
 * 用户注册请求
 */
@Data
public class RegisterRequest {

    private String username;

    private String password;

    private String confirmPassword;

    private String email;

    private String captcha;

    private String captchaUuid;

    private Boolean agreeAgreement;
}
