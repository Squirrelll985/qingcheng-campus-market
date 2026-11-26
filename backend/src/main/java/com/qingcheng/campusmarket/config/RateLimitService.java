package com.qingcheng.campusmarket.config;

import com.qingcheng.campusmarket.common.BizException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 单机部署下的轻量限流。按“用户 + 动作”记录上一次操作时间，
 * 满足课程设计场景；若部署多实例，可替换为 Redis 实现。
 */
@Component
public class RateLimitService {

    private final Map<String, Long> lastAction = new ConcurrentHashMap<>();

    public synchronized void check(String key, int seconds) {
        long now = System.currentTimeMillis();
        Long last = lastAction.get(key);
        if (last != null && now - last < seconds * 1000L) {
            long wait = seconds - (now - last) / 1000;
            throw new BizException("操作太频繁，请 " + Math.max(wait, 1) + " 秒后再试");
        }
        lastAction.put(key, now);
    }
}
