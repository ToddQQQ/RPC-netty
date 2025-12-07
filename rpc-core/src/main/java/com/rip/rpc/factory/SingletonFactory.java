package com.rip.rpc.factory;

import lombok.SneakyThrows;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class SingletonFactory {
    private static final Map<Class<?>,Object> INSTANCE_CACHE = new ConcurrentHashMap<>();
    private SingletonFactory() {}
    @SneakyThrows
    public static <T> T getInstance(Class<T> clazz) {
        if(Objects.isNull(clazz)) {
            throw new NullPointerException("clazz is null");
        }

        if(INSTANCE_CACHE.containsKey(clazz)) {
            //return (T) INSTANCE_CACHE.get(clazz);
            return clazz.cast(INSTANCE_CACHE.get(clazz));
        }

        synchronized (SingletonFactory.class) {
            if(INSTANCE_CACHE.containsKey(clazz)) {
                return clazz.cast(INSTANCE_CACHE.get(clazz));
            }
            T t=  clazz.getConstructor().newInstance();
            INSTANCE_CACHE.put(clazz,t);
            return t;
        }
    }
}
