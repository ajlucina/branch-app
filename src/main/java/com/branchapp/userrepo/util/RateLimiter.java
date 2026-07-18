package com.branchapp.userrepo.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public abstract class RateLimiter<K> {

    private final int maxRequests;
    private final long timeToLive;
    private final static Supplier<Long> currentTime = CommonUtil::currentTime;

    private final ConcurrentHashMap<K, RequestCounter> cache = new ConcurrentHashMap<>();

    protected RateLimiter(int maxRequests, int timeToLive) {
        this.maxRequests = maxRequests;
        this.timeToLive = CommonUtil.minutesToNano(timeToLive);
    }

    public boolean exceededRequests(K key) {

        var requestCounter = cache.compute(key, (k, reqCntr) -> {
            if (reqCntr == null || reqCntr.expiresIn <= currentTime.get()) {
                return new RequestCounter(currentTime.get() + timeToLive);
            }
            reqCntr.count.incrementAndGet();
            return reqCntr;
        });

        return requestCounter.count.get() > maxRequests;
    }

    private static class RequestCounter {
        private final long expiresIn;
        private final AtomicInteger count;

        private RequestCounter(long expiresIn) {
            this.expiresIn = expiresIn;
            this.count = new AtomicInteger(1);
        }
    }
}