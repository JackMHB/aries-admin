package com.aries.admin.common.response;

import com.aries.admin.module.system.entity.SysUser;
import lombok.Data;

import java.util.Map;

/**
 * 登录响应DTO
 *
 * @author aries
 * @version 1.0
 * @date 2026-06-05
 */
@Data
public class LoginResponse {

    private String token;

    private String tokenType = "Bearer";

    private Long expiresIn;

    private String loginType;


    private SysUser sysUserInfo;

    private Map<String, Object> extraInfo;

    /** 等保：密码已超过安全周期，需引导修改 */
    private boolean needChangePwd;

    public LoginResponse() {
    }

    public LoginResponse(String token, Long expiresIn, String loginType, Map<String, Object> extraInfo) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.loginType = loginType;
        this.extraInfo = extraInfo;
    }
}
