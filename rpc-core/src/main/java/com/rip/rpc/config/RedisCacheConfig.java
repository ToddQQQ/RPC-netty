package com.rip.rpc.config;

public final class RedisCacheConfig {
    private RedisCacheConfig() {
    }

    public static String getHost() {
        return System.getProperty("redisHost",
                System.getenv().getOrDefault("REDIS_HOST", "127.0.0.1"));
    }

    public static int getPort() {
        String v = System.getProperty("redisPort",
                System.getenv().getOrDefault("REDIS_PORT", "6379"));
        return Integer.parseInt(v);
    }

    public static int getTimeoutMs() {
        String v = System.getProperty("redisTimeoutMs",
                System.getenv().getOrDefault("REDIS_TIMEOUT_MS", "2000"));
        return Integer.parseInt(v);
    }
}
