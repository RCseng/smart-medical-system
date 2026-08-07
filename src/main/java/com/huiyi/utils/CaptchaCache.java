package com.huiyi.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 验证码缓存（基于 Redis，2 分钟过期）
 */
@Component
public class CaptchaCache {

    private static final long EXPIRE_MINUTES = 2;
    private static final String PREFIX = "captcha:";

    @Autowired
    private StringRedisTemplate redis;

    public void put(String uuid, String code) {
        redis.opsForValue().set(PREFIX + uuid, code, EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    /**
     * 校验验证码，一次有效（校验后立即删除）
     */
    public boolean verify(String uuid, String code) {
        if (uuid == null || code == null) {
            return false;
        }
        String cached = redis.opsForValue().get(PREFIX + uuid);
        if (cached == null) {
            return false;
        }
        redis.delete(PREFIX + uuid);
        return cached.equalsIgnoreCase(code);
    }
}
