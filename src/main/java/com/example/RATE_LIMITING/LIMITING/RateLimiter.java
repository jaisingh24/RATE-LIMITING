package com.example.RATE_LIMITING.LIMITING;

public interface RateLimiter {
    boolean allowrequest(String key);
}
