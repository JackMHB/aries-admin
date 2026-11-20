package com.aries.admin.module.auth;

import lombok.RequiredArgsConstructor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.aries.admin.common.repeatsubmit.RepeatSubmit;
import com.aries.admin.common.result.Result;
import com.aries.admin.common.request.RegisterRequest;
import com.aries.admin.security.service.AuthRegisterService;
import com.aries.admin.security.service.LoginCaptchaService;
import com.aries.admin.common.util.LoginIdUtils;
import com.aries.admin.common.request.LoginRequest;
import com.aries.admin.common.request.UpdateProfileRequest;
import com.aries.admin.common.request.ChangePasswordRequest;
import com.aries.admin.common.response.LoginResponse;
import com.aries.admin.common.enums.BusinessType;
import com.aries.admin.module.system.entity.SysUser;
import com.aries.admin.module.system.service.IAuthService;
import com.aries.admin.module.system.service.ISysSettingService;
import com.aries.admin.module.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.SecureRandom;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * 认证控制器
 *
 * @author aries
 * @version 1.0
 * @date 2026-06-05
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final com.aries.admin.security.crypto.CryptoService cryptoService;

    
    private final IAuthService authService;

    
    private final ISysUserService sysUserService;

    
    private final ISysSettingService settingService;

    
    private final LoginCaptchaService loginCaptchaService;

    
    private final AuthRegisterService authRegisterService;

    /**
     * 多端统一登录
     */
    @RepeatSubmit(interval = 3000, message = "登录请求处理中，请勿重复提交")
    @PostMapping("/login")
    public Result<LoginResponse> login(
                                       @Validated @RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.login(loginRequest);
        return Result.success("登录成功", response);
    }




    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        authService.logout();
        return Result.success("登出成功");
    }

    /**
     * 获取当前登录用户信息（【强制】 PII 出参加密示范：@EncryptResponse，规范 10.4.2）
     */
    @GetMapping("/me")
    @com.aries.admin.security.crypto.EncryptResponse
    public Result<SysUser> getUserInfo() {
        SysUser currentUser = authService.getCurrentUser();
        return Result.success("获取用户信息成功", currentUser);
    }

    /**
     * 检查登录状态
     */
    @GetMapping("/check")
    public Result<Map<String, Object>> checkLogin() {
        Map<String, Object> data = new HashMap<>();
        data.put("isLogin", StpUtil.isLogin());

        if (StpUtil.isLogin()) {
            data.put("loginId", StpUtil.getLoginId());
            data.put("tokenTimeout", StpUtil.getTokenTimeout());
        }

        return Result.success("检查登录状态成功", data);
    }

    /**
     * 获取 Token 信息
     */
    @GetMapping("/token")
    public Result<Map<String, Object>> getTokenInfo() {
        if (!StpUtil.isLogin()) {
            return Result.error("用户未登录");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("tokenName", StpUtil.getTokenName());
        data.put("isLogin", StpUtil.isLogin());
        data.put("loginId", StpUtil.getLoginId());
        data.put("loginType", StpUtil.getLoginType());
        data.put("tokenTimeout", StpUtil.getTokenTimeout());
        data.put("sessionTimeout", StpUtil.getSessionTimeout());
        data.put("tokenSessionTimeout", StpUtil.getTokenSessionTimeout());
        data.put("tokenActiveTimeout", StpUtil.getTokenActiveTimeout());

        return Result.success("获取Token信息成功", data);
    }

    /**
     * 生成图形验证码（JSON：uuid + base64 图片）
     */
    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha() {
        if (!settingService.isLoginCaptchaEnabled() && !settingService.isRegisterCaptchaEnabled()) {
            return Result.error("当前未开启验证码");
        }
        try {
            String code = generateCaptcha();
            String uuid = loginCaptchaService.create(code);
            BufferedImage image = createCaptchaImage(code);
            String base64 = imageToBase64(image);

            Map<String, String> data = new HashMap<>();
            data.put("uuid", uuid);
            data.put("img", "data:image/png;base64," + base64);
            return Result.success("获取验证码成功", data);
        } catch (IOException e) {
            return Result.error("生成验证码失败");
        }
    }

    /**
     * 登录页公开配置（验证码开关、记住我等）
     */
    @GetMapping("/login-config")
    public Result<Map<String, Object>> loginConfig() {
        Map<String, Object> data = new HashMap<>();
        data.put("captchaEnabled", settingService.isLoginCaptchaEnabled());
        data.put("captchaType", "image");
        data.put("rememberMeEnabled", settingService.isLoginRememberMeEnabled());
        data.put("registerEnabled", settingService.isRegisterEnabled());
        return Result.success(data);
    }

    /**
     * 注册页配置
     */
    @GetMapping("/register-config")
    public Result<Map<String, Object>> registerConfig() {
        return Result.success(authRegisterService.getRegisterConfig());
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Validated @RequestBody RegisterRequest request) {
        Map<String, Object> data = authRegisterService.register(request);
        return Result.success(String.valueOf(data.get("message")), data);
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refreshToken() {
        if (!StpUtil.isLogin()) {
            return Result.error("用户未登录");
        }

        // 刷新Token
        StpUtil.renewTimeout(StpUtil.getTokenTimeout());

        Map<String, Object> data = new HashMap<>();
        data.put("token", StpUtil.getTokenValue());
        data.put("refreshToken", StpUtil.getTokenValue());
        data.put("tokenTimeout", StpUtil.getTokenTimeout());

        return Result.success("Token刷新成功", data);
    }

    /**
     * 踢出用户
     */
    @PostMapping("/kickout/{userId}")
    @SaCheckPermission("system:user:edit")
    public Result<String> kickout(@PathVariable Long userId) {
        if (!StpUtil.isLogin()) {
            return Result.error("用户未登录");
        }

        StpUtil.kickout(LoginIdUtils.sysUser(userId));

        return Result.success("用户已被踢出");
    }

    /**
     * 生成随机验证码
     */
    private String generateCaptcha() {
        // 去除易混字形（0/O、1/l/I），降低人工辨识失败率
        String chars = "23456789ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz";
        Random random = new SecureRandom();
        StringBuilder captcha = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            captcha.append(chars.charAt(random.nextInt(chars.length())));
        }
        return captcha.toString();
    }

    /**
     * 创建验证码图片
     */
    private BufferedImage createCaptchaImage(String captcha) {
        int width = 120;
        int height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 设置背景色
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // 设置字体
        g.setFont(new Font("Arial", Font.BOLD, 20));

        // 生成随机颜色并绘制验证码
        Random random = new SecureRandom();
        for (int i = 0; i < captcha.length(); i++) {
            g.setColor(new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256)));
            g.drawString(String.valueOf(captcha.charAt(i)), 20 + i * 25, 25);
        }

        // 添加干扰线
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256)));
            g.drawLine(random.nextInt(width), random.nextInt(height),
                      random.nextInt(width), random.nextInt(height));
        }

        g.dispose();
        return image;
    }

    private String imageToBase64(BufferedImage image) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", outputStream);
        return Base64.getEncoder().encodeToString(outputStream.toByteArray());
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public Result<String> updateProfile(
                                        @Validated @RequestBody UpdateProfileRequest request) {
        if (!StpUtil.isLogin()) {
            return Result.error("用户未登录");
        }

        // 获取当前用户ID
        Long currentUserId = LoginIdUtils.parseSysUserId(StpUtil.getLoginId());
        if (currentUserId == null) {
            return Result.error("非后台用户，无权操作");
        }

        // 构建更新的用户信息
        SysUser updateUser = new SysUser();
        updateUser.setId(currentUserId);
        updateUser.setNickname(request.getNickname());
        updateUser.setRealName(request.getRealName());
        updateUser.setEmail(request.getEmail());
        updateUser.setPhone(request.getPhone());
        updateUser.setGender(request.getGender());
        updateUser.setAvatar(request.getAvatar());
        updateUser.setBirthday(request.getBirthday());
        updateUser.setRemark(request.getRemark());

        boolean success = sysUserService.updatePersonalInfo(updateUser);

        if (success) {
            return Result.success("个人信息更新成功");
        } else {
            return Result.error("个人信息更新失败");
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/changePassword")
    public Result<String> changePassword(
                                         @Validated @RequestBody ChangePasswordRequest request) {
        if (!StpUtil.isLogin()) {
            return Result.error("用户未登录");
        }

        // 获取当前用户ID
        Long currentUserId = LoginIdUtils.parseSysUserId(StpUtil.getLoginId());
        if (currentUserId == null) {
            return Result.error("非后台用户，无权操作");
        }

        boolean success = authService.changePassword(currentUserId, request.getOldPassword(), request.getNewPassword());

        if (success) {
            return Result.success("密码修改成功");
        } else {
            return Result.error("密码修改失败，请检查原密码是否正确");
        }
    }

    /**
     * 发送验证码
     */
    @PostMapping("/captcha")
    public Result<String> sendCaptcha(
                                      @RequestParam String mobile) {
        boolean success = authService.sendCaptcha(mobile);

        if (success) {
            return Result.success("验证码发送成功");
        } else {
            return Result.error("验证码发送失败");
        }
    }
    /**
     * 获取加密协商密钥（规范 10.4.2）：RSA 公钥 + AES 密钥；加密开关关闭时返回 enabled=false
     *
     * @return 密钥协商结果
     */
    @GetMapping("/crypto-key")
    public com.aries.admin.common.result.Result<java.util.Map<String, String>> cryptoKey() {
        if (!cryptoService.isEnabled()) {
            return com.aries.admin.common.result.Result.success(java.util.Map.of("enabled", "false"));
        }
        return com.aries.admin.common.result.Result.success(java.util.Map.of(
                "enabled", "true",
                "publicKey", String.valueOf(cryptoService.getPublicKey()),
                "aesKey", String.valueOf(cryptoService.getEncryptedAesKey()),
                "algorithm", String.valueOf(cryptoService.getAlgorithm())));
    }

}
