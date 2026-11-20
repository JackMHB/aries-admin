package com.aries.admin.security.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 登录图形验证码（Redis 存储，适配前后端分离）
 */
@Service
@RequiredArgsConstructor
public class LoginCaptchaService {

    private static final String CAPTCHA_KEY_PREFIX = "sys:login:captcha:";
    private static final long CAPTCHA_TTL_MINUTES = 5;

    private final StringRedisTemplate stringRedisTemplate;

    public String create(String code) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        stringRedisTemplate.opsForValue().set(
                CAPTCHA_KEY_PREFIX + uuid,
                code.toLowerCase(),
                CAPTCHA_TTL_MINUTES,
                TimeUnit.MINUTES
        );
        return uuid;
    }

    public boolean validate(String uuid, String input) {
        if (!StringUtils.hasText(uuid) || !StringUtils.hasText(input)) {
            return false;
        }
        String key = CAPTCHA_KEY_PREFIX + uuid;
        String stored = stringRedisTemplate.opsForValue().get(key);
        if (!StringUtils.hasText(stored)) {
            return false;
        }
        stringRedisTemplate.delete(key);
        // 全角→半角归一化（中文输入法残留场景），再忽略大小写比较
        StringBuilder sb = new StringBuilder();
        for (char c : input.trim().toCharArray()) {
            if (c >= 0xFF01 && c <= 0xFF5E) {
                sb.append((char) (c - 0xFEE0));
            } else {
                sb.append(c);
            }
        }
        return stored.equalsIgnoreCase(sb.toString());
    }
}
