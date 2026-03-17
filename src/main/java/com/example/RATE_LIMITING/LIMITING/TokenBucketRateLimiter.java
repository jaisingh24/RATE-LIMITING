package com.example.RATE_LIMITING.LIMITING;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketRateLimiter implements RateLimiter {
    private static class Bucket {
        int tokens;
        long lastRefillTime;

        Bucket(int tokens, long lastRefillTime) {
            this.tokens = tokens;
            this.lastRefillTime = lastRefillTime;
        }
    }
    private final int capacity = 10;
    private final int refillRatePerSecond = 1;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();


    @Override
    public boolean allowrequest(String key) {
        Bucket bucket = buckets.computeIfAbsent(
                key,
                k -> new Bucket(capacity, System.currentTimeMillis())
        );

        synchronized (bucket) {
            refill(bucket);

            if (bucket.tokens > 0) {
                bucket.tokens--;
                return true;
            }
            return false;
        }
    }

    private void refill(Bucket bucket) {
        long now = System.currentTimeMillis();
        long secondsPassed = (now - bucket.lastRefillTime) / 1000;

        if (secondsPassed > 0) {
            int tokensToAdd = (int) (secondsPassed * refillRatePerSecond);
            bucket.tokens = Math.min(capacity, bucket.tokens + tokensToAdd);
            bucket.lastRefillTime = now;
        }
    }

}
