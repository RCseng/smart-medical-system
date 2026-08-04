package com.huiyi.utils;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 验证码本地缓存（一次性、2分钟过期）
 */
@Component
public class CaptchaCache {

    private static final long EXPIRE_MS = 2 * 60 * 1000;

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public void put(String uuid, String code) {
        cache.put(uuid, new CacheEntry(code, System.currentTimeMillis()));
    }

    public boolean verify(String uuid, String code) {
        CacheEntry entry = cache.remove(uuid);
        if (entry == null) {
            return false;
        }
        if (System.currentTimeMillis() - entry.createTime > EXPIRE_MS) {
            return false;
        }
        return entry.code.equalsIgnoreCase(code);
    }

    private static class CacheEntry {
        String code;
        long createTime;

        CacheEntry(String code, long createTime) {
            this.code = code;
            this.createTime = createTime;
        }
    }
}
