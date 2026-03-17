package com.example.RATE_LIMITING.LIMITING;
import com.example.RATE_LIMITING.LIMITING.RateLimiter;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

public class RedisTokenBucketRateLimiter  implements RateLimiter{
    private final StringRedisTemplate redisTemplate;

    private static final int CAPACITY = 10;
    private static final int WINDOW_SECONDS = 10;

    public RedisTokenBucketRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean allowrequest(String key) {
        System.out.println("REDIS LIMITER HIT for key = " + key);

        String redisKey = "rate_limit:" + key;

        Long current = redisTemplate.opsForValue().increment(redisKey);

        if (current == 1) {
            redisTemplate.expire(redisKey, WINDOW_SECONDS, TimeUnit.SECONDS);
        }

        return current <= CAPACITY;
    }

}
