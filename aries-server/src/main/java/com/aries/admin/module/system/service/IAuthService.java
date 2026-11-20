package com.aries.admin.module.system.service;

import com.aries.admin.common.request.LoginRequest;
import com.aries.admin.common.response.LoginResponse;
import com.aries.admin.module.system.entity.SysUser;

/**
 * 认证服务接口
 *
 * @author aries
 * @version 1.0
 * @date 2026-06-05
 */
public interface IAuthService {

    /**
     * 多端统一登录
     *
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    SysUser getCurrentUser();

    /**
     * 检查密码是否正确
     *
     * @param inputPassword  输入的密码
     * @param storedPassword 存储的密码
     * @return 是否验证成功
     */
    boolean checkPassword(String inputPassword, String storedPassword);

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param oldPassword 原密码
     * @param newPassword 新密码
     * @return 是否成功
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 发送验证码（APP登录使用）
     *
     * @param mobile 手机号
     * @return 是否发送成功
     */
    boolean sendCaptcha(String mobile);


}
