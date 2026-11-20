package com.aries.admin.security.service;

import com.aries.admin.common.exception.BusinessException;
import com.aries.admin.module.system.service.ISysSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录失败次数与账号锁定
 */
@Service
@RequiredArgsConstructor
public class LoginLockService {

    private static final String FAIL_KEY_PREFIX = "sys:login:fail:";
    private static final String LOCK_KEY_PREFIX = "sys:login:lock:";

    private final StringRedisTemplate stringRedisTemplate;
    private final ISysSettingService settingService;

    public void checkLocked(String username) {
        String lockKey = LOCK_KEY_PREFIX + username;
        String lockUntil = stringRedisTemplate.opsForValue().get(lockKey);
        if (lockUntil == null) {
            return;
        }
        long untilMs = Long.parseLong(lockUntil);
        long now = System.currentTimeMillis();
        if (now < untilMs) {
            long remainMinutes = Math.max(1, (untilMs - now + 59_999) / 60_000);
            throw BusinessException.of("账号已锁定，请 " + remainMinutes + " 分钟后再试");
        }
        stringRedisTemplate.delete(lockKey);
        stringRedisTemplate.delete(FAIL_KEY_PREFIX + username);
    }

    public void recordFailure(String username) {
        int maxRetry = settingService.getLoginMaxRetry();
        int lockMinutes = settingService.getLoginLockMinutes();
        String failKey = FAIL_KEY_PREFIX + username;
        Long count = stringRedisTemplate.opsForValue().increment(failKey);
        if (count != null && count == 1L) {
            stringRedisTemplate.expire(failKey, lockMinutes, TimeUnit.MINUTES);
        }
        if (count != null && count >= maxRetry) {
            long lockUntil = System.currentTimeMillis() + lockMinutes * 60_000L;
            stringRedisTemplate.opsForValue().set(
                    LOCK_KEY_PREFIX + username,
                    String.valueOf(lockUntil),
                    lockMinutes,
                    TimeUnit.MINUTES
            );
            stringRedisTemplate.delete(failKey);
            throw BusinessException.of("登录失败次数过多，账号已锁定 " + lockMinutes + " 分钟");
        }
    }

    public void clearFailure(String username) {
        stringRedisTemplate.delete(FAIL_KEY_PREFIX + username);
        stringRedisTemplate.delete(LOCK_KEY_PREFIX + username);
    }

    public int remainingAttempts(String username) {
        String failKey = FAIL_KEY_PREFIX + username;
        String val = stringRedisTemplate.opsForValue().get(failKey);
        int maxRetry = settingService.getLoginMaxRetry();
        if (!org.springframework.util.StringUtils.hasText(val)) {
            return maxRetry;
        }
        return Math.max(0, maxRetry - Integer.parseInt(val));
    }
}
