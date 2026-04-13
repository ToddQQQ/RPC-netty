package com.rip.rpc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Cacheable {
    long ttlMs() default 10_000;       // 正常缓存 TTL
    long nullTtlMs() default 2_000;    // 空值缓存 TTL（防穿透）
    long jitterMs() default 500;       // TTL 抖动（防雪崩）
    boolean cacheNull() default true;  // 是否缓存 null
    String key() default "";
}
