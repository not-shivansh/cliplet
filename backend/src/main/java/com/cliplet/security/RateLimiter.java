package com.cliplet.security;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class RateLimiter {

    private final int limit;
    private final long windowMillis;
    private final ConcurrentHashMap<String, ConcurrentLinkedQueue<Long>> clientRequests = new ConcurrentHashMap<>();

    public RateLimiter(int limit, long windowMillis) {
        this.limit = limit;
        this.windowMillis = windowMillis;
    }

    public boolean tryAcquire(String ip) {
        long now = System.currentTimeMillis();
        ConcurrentLinkedQueue<Long> timestamps = clientRequests.computeIfAbsent(ip, k -> new ConcurrentLinkedQueue<>());

        // Remove timestamps older than the sliding window
        while (!timestamps.isEmpty() && (now - timestamps.peek() > windowMillis)) {
            timestamps.poll();
        }

        if (timestamps.size() < limit) {
            timestamps.add(now);
            return true;
        }

        return false;
    }
}
