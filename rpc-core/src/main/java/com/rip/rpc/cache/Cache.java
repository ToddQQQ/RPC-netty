package com.rip.rpc.cache;

public interface Cache {
    byte[] get(String key);
    void set(String key, byte[] value,long ttlMs);
    void delete(String key);
}
