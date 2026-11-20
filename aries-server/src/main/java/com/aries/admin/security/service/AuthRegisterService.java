package com.aries.admin.security.service;

import com.aries.admin.common.request.RegisterRequest;
import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.common.util.PasswordPolicyValidator;
import com.aries.admin.module.system.dto.SysSettingDTO;
import com.aries.admin.module.system.entity.SysRole;
import com.aries.admin.module.system.entity.SysUser;
import com.aries.admin.module.system.service.ISysRoleService;
import com.aries.admin.module.system.service.ISysSettingService;
import com.aries.admin.module.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 前台用户注册
 */
@Service
@RequiredArgsConstructor
public class AuthRegisterService {

    private final ISysSettingService settingService;
    private final ISysUserService sysUserService;
    private final ISysRoleService sysRoleService;
    private final LoginCaptchaService loginCaptchaService;

    public Map<String, Object> getRegisterConfig() {
        SysSettingDTO setting = settingService.getAll();
        Map<String, Object> data = new HashMap<>();
        data.put("registerEnabled", Boolean.TRUE.equals(setting.getRegisterEnabled()));
        data.put("needCaptcha", setting.getRegisterNeedCaptcha() != Boolean.FALSE);
        data.put("needEmail", Boolean.TRUE.equals(setting.getRegisterNeedEmail()));
        data.put("agreement", setting.getRegisterAgreement() != null ? setting.getRegisterAgreement() : "");
        return data;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> register(RegisterRequest request) {
        SysSettingDTO setting = settingService.getAll();
        if (!Boolean.TRUE.equals(setting.getRegisterEnabled())) {
            throw BusinessException.of("系统未开放注册");
        }

        validateAgreement(request, setting);
        validateCaptcha(request, setting);
        validateBasicFields(request, setting);

        String username = request.getUsername().trim();
        if (!sysUserService.checkUsernameUnique(username, null)) {
            throw BusinessException.of("用户名已存在");
        }

        String email = StringUtils.hasText(request.getEmail()) ? request.getEmail().trim() : null;
        if (StringUtils.hasText(email) && !sysUserService.checkEmailUnique(email, null)) {
            throw BusinessException.of("邮箱已被注册");
        }

        SysRole role = resolveDefaultRole(setting.getRegisterDefaultRole());
        if (role == null && "user".equalsIgnoreCase(setting.getRegisterDefaultRole())) {
            role = resolveDefaultRole("common");
        }
        if (role == null && "user".equalsIgnoreCase(setting.getRegisterDefaultRole())) {
            role = resolveDefaultRole("COMMON_USER");
        }
        if (role == null) {
            throw BusinessException.of("默认角色未配置或不存在，请联系管理员");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setNickname(username);
        user.setPassword(request.getPassword());
        user.setEmail(email);
        user.setUserType(1);
        user.setLoginCount(0);
        user.setRoleIds(Collections.singletonList(role.getId()));

        boolean needEmailVerify = Boolean.TRUE.equals(setting.getRegisterNeedEmail());
        user.setStatus(needEmailVerify ? 0 : 1);

        sysUserService.insertUser(user);

        Map<String, Object> result = new HashMap<>();
        result.put("username", username);
        result.put("needEmailVerify", needEmailVerify);
        result.put("message", needEmailVerify ? "注册成功，请完成邮箱验证后登录" : "注册成功，请登录");
        return result;
    }

    private void validateAgreement(RegisterRequest request, SysSettingDTO setting) {
        String agreement = setting.getRegisterAgreement();
        if (StringUtils.hasText(agreement) && !Boolean.TRUE.equals(request.getAgreeAgreement())) {
            throw BusinessException.of("请先阅读并同意用户协议");
        }
    }

    private void validateCaptcha(RegisterRequest request, SysSettingDTO setting) {
        if (setting.getRegisterNeedCaptcha() == Boolean.FALSE) {
            return;
        }
        if (!loginCaptchaService.validate(request.getCaptchaUuid(), request.getCaptcha())) {
            throw BusinessException.of("验证码错误或已过期");
        }
    }

    private void validateBasicFields(RegisterRequest request, SysSettingDTO setting) {
        if (!StringUtils.hasText(request.getUsername())) {
            throw BusinessException.of("用户名不能为空");
        }
        if (!StringUtils.hasText(request.getPassword())) {
            throw BusinessException.of("密码不能为空");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw BusinessException.of("两次输入的密码不一致");
        }
        PasswordPolicyValidator.validate(request.getPassword(), setting);

        if (Boolean.TRUE.equals(setting.getRegisterNeedEmail())) {
            if (!StringUtils.hasText(request.getEmail())) {
                throw BusinessException.of("邮箱不能为空");
            }
            if (!request.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
                throw BusinessException.of("邮箱格式不正确");
            }
        }
    }

    private SysRole resolveDefaultRole(String roleCodeOrKey) {
        if (!StringUtils.hasText(roleCodeOrKey)) {
            roleCodeOrKey = "common";
        }
        SysRole role = sysRoleService.selectByRoleCode(roleCodeOrKey);
        if (role == null) {
            role = sysRoleService.selectByRoleKey(roleCodeOrKey);
        }
        if (role != null && (role.getStatus() == null || role.getStatus() == 0)) {
            return null;
        }
        return role;
    }
}
