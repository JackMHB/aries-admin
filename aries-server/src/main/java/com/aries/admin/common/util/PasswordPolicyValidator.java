package com.aries.admin.common.util;

import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.module.system.dto.SysSettingDTO;
import org.springframework.util.StringUtils;

/**
 * 密码策略校验（读取系统配置）
 */
public final class PasswordPolicyValidator {

    private PasswordPolicyValidator() {
    }

    public static void validate(String password, SysSettingDTO setting) {
        if (!StringUtils.hasText(password)) {
            throw BusinessException.of("密码不能为空");
        }
        int minLen = setting.getPasswordMinLength() != null ? setting.getPasswordMinLength() : 6;
        int maxLen = setting.getPasswordMaxLength() != null ? setting.getPasswordMaxLength() : 20;
        if (password.length() < minLen || password.length() > maxLen) {
            throw BusinessException.of("密码长度需在 " + minLen + " ~ " + maxLen + " 位之间");
        }
        if (Boolean.TRUE.equals(setting.getPasswordRequireUpper()) && !password.matches(".*[A-Z].*")) {
            throw BusinessException.of("密码需包含大写字母");
        }
        if (Boolean.TRUE.equals(setting.getPasswordRequireLower()) && !password.matches(".*[a-z].*")) {
            throw BusinessException.of("密码需包含小写字母");
        }
        if (Boolean.TRUE.equals(setting.getPasswordRequireDigit()) && !password.matches(".*\\d.*")) {
            throw BusinessException.of("密码需包含数字");
        }
        if (Boolean.TRUE.equals(setting.getPasswordRequireSpecial()) && !password.matches(".*[^A-Za-z0-9].*")) {
            throw BusinessException.of("密码需包含特殊字符");
        }
    }
}
