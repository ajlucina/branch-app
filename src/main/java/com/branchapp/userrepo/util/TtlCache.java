package com.branchapp.userrepo.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

public abstract class TtlCache<K, V>  {

    private final ConcurrentHashMap<K, Entry<V>> cache = new ConcurrentHashMap<>();
    private final static Supplier<Long> currentTime = CommonUtil::currentTime;

    private final long timeToLive;
    private final long cleanupIntervalTime = CommonUtil.minutesToNano(5L);

    private final AtomicLong cleanUpTimeElapsed = new AtomicLong();
    private final AtomicBoolean isCleaning = new AtomicBoolean(false);

    private final ExecutorService executor =  Executors.newVirtualThreadPerTaskExecutor();

    protected TtlCache(long timeToLive) {
        this.timeToLive = CommonUtil.minutesToNano(timeToLive);
        cleanUpTimeElapsed.set(currentTime.get() + cleanupIntervalTime);
    }

    private static class Entry<V> {
        final V value;
        final long expiryTime;

        Entry(V value, long timeToLive) {
            this.value = value;
            this.expiryTime = currentTime.get() + timeToLive;
        }

        boolean isExpired() {
            return currentTime.get() >= expiryTime;
        }
        
    }

    public V get(K key) {

        var entry = cache.get(key);

        if (entry == null || entry.isExpired())
            return null;

        runAsyncCleanup();

        return entry.value;
    }

    public void put(K key, V value) {
        cache.put(key, new Entry<>(value, timeToLive));
    }

    public void remove(K key) {
        cache.remove(key);
    }

    private void runAsyncCleanup() {

        if (currentTime.get() < cleanUpTimeElapsed.get() )
            return;

        if (isCleaning.compareAndSet(false, true)) {
            cleanUpTimeElapsed.set(currentTime.get() + cleanupIntervalTime);

            executor.execute(() -> {
                try {
                    cache.entrySet().removeIf(e -> e.getValue().isExpired());
                } finally {
                    isCleaning.set(false); // Reset when done
                }
            });
        }
    }
}