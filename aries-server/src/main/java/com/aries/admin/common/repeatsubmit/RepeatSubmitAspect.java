package com.aries.admin.common.repeatsubmit;

import com.aries.admin.common.context.UserContext;
import com.aries.admin.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.concurrent.TimeUnit;

/**
 * 防重复提交切面：Redis setIfAbsent 抢占令牌。
 * key = 类.方法 + 用户 + 请求参数摘要；interval>0 时间窗自动过期，interval=0 方法执行完主动释放。
 *
 * @author aries
 */
@Aspect
@Component
@RequiredArgsConstructor
public class RepeatSubmitAspect {

    private static final String KEY_PREFIX = "repeat:submit:";

    private final StringRedisTemplate stringRedisTemplate;

    @Around("@annotation(repeatSubmit)")
    public Object around(ProceedingJoinPoint joinPoint, RepeatSubmit repeatSubmit) throws Throwable {
        String key = buildKey(joinPoint);
        long interval = repeatSubmit.interval();

        Boolean acquired;
        if (interval > 0) {
            acquired = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", interval, TimeUnit.MILLISECONDS);
        } else {
            acquired = stringRedisTemplate.opsForValue().setIfAbsent(key, "1");
        }

        if (!Boolean.TRUE.equals(acquired)) {
            throw new BusinessException(repeatSubmit.message());
        }

        try {
            return joinPoint.proceed();
        } finally {
            if (interval <= 0) {
                stringRedisTemplate.delete(key);
            }
        }
    }

    private String buildKey(ProceedingJoinPoint joinPoint) {
        String signature = joinPoint.getSignature().toShortString();
        Long userId = UserContext.getCurrentUserId();
        String clientIp = currentIp();
        String argsDigest = digest(joinPoint.getArgs());
        return KEY_PREFIX + signature + ":" + userId + ":" + clientIp + ":" + argsDigest;
    }

    private String currentIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest().getRemoteAddr() : "unknown";
    }

    private String digest(Object[] args) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            for (Object arg : args) {
                md.update((arg == null ? "null" : String.valueOf(arg)).getBytes(StandardCharsets.UTF_8));
                md.update((byte) '|');
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (Exception e) {
            return String.valueOf(args == null ? 0 : args.length);
        }
    }
}
