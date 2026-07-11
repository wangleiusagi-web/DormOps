package com.dormops.project.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis操作共通ユーティリティクラス。
 * {@code RedisTemplate} を直接ハードコーディングして使用することを禁止し、
 * すべてのRedisアクセスは本クラス経由で行う。
 */
@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 値を保存する（有効期限なし）。
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 値を保存する（有効期限あり）。
     *
     * @param timeout 有効期限
     * @param unit    時間単位
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 値を取得する。
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * キーが存在するかどうかを判定する。
     */
    public boolean hasKey(String key) {
        Boolean result = redisTemplate.hasKey(key);
        return result != null && result;
    }

    /**
     * キーを削除する。
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }
}
