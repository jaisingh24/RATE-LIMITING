package com.example.RATE_LIMITING.CONTROLLER;
import com.example.RATE_LIMITING.LIMITING.RateLimiter;
import com.example.RATE_LIMITING.LIMITING.RedisTokenBucketRateLimiter;
import com.example.RATE_LIMITING.LIMITING.TokenBucketRateLimiter;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class test_controller
{

    private final RateLimiter rateLimiter;

    public test_controller(StringRedisTemplate redisTemplate) {
        this.rateLimiter = new RedisTokenBucketRateLimiter(redisTemplate);
    }

    @GetMapping("/api/test")
    public ResponseEntity<String> test(
            @RequestHeader(value = "X-USER-ID", required = false) String userId) {

        String key = (userId == null) ? "anonymous" : userId;

        if (!rateLimiter.allowrequest(key)) {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Rate limit exceeded");
        }

        return ResponseEntity.ok("Request allowed");
    }
}
