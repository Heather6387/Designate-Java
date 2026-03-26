package com.example.seckill.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 接口防刷：登录/注册单 IP 1 分钟内最多 N 次（Redis 实现）。
 * 本地开发环境（localhost/127.0.0.1）放宽限制到100次，方便多账号测试。
 * Redis 不可用时自动放行，不阻塞正常功能。拒绝时记录限流指标。
 */
@Service
public class RateLimitService {

    private static final String AUTH_LIMIT_PREFIX = "seckill:limit:auth:ip:";
    private static final int AUTH_LIMIT_MAX = 5;
    private static final int AUTH_LIMIT_MAX_LOCAL = 100; // 本地开发环境放宽限制
    private static final long AUTH_LIMIT_WINDOW_SECONDS = 60;

    private final StringRedisTemplate redis;
    private final SeckillMetricsService metricsService;

    public RateLimitService(StringRedisTemplate redis, SeckillMetricsService metricsService) {
        this.redis = redis;
        this.metricsService = metricsService;
    }

    public boolean tryAuthByIp(String clientIp) {
        try {
            String key = AUTH_LIMIT_PREFIX + clientIp;
            Long count = redis.opsForValue().increment(key);
            if (count == null) return true;
            if (count == 1) {
                redis.expire(key, AUTH_LIMIT_WINDOW_SECONDS, TimeUnit.SECONDS);
            }
            // 本地开发环境放宽限制
            int maxLimit = isLocalIp(clientIp) ? AUTH_LIMIT_MAX_LOCAL : AUTH_LIMIT_MAX;
            if (count > maxLimit) {
                metricsService.recordLimitReject();
                return false;
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    private boolean isLocalIp(String ip) {
        if (ip == null) return false;
        return ip.equals("127.0.0.1") || ip.equals("localhost") || ip.equals("0:0:0:0:0:0:0:1") || ip.startsWith("192.168.") || ip.startsWith("10.");
    }
}
