package com.rip.rpc.cache;

import com.rip.rpc.config.RedisCacheConfig;
import redis.clients.jedis.JedisPooled;
//import redis.clients.jedis.JedisPooled;


public class RedisCache implements Cache {
    private final JedisPooled jedis;

    public RedisCache(){
        this.jedis=new JedisPooled(
                RedisCacheConfig.getHost(),
                RedisCacheConfig.getPort()
                //RedisCacheConfig.getTimeoutMs()
        );
    }

    @Override
    public byte[] get(String key) {
        return jedis.get(key.getBytes());
    }

    @Override
    public void set(String key, byte[] value, long ttlMs) {
        jedis.psetex(key.getBytes(), ttlMs, value);
    }

    @Override
    public void delete(String key) {
        jedis.del(key.getBytes());
    }
}
