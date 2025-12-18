package com.rip.rpc.handler;

import com.rip.rpc.annotation.Limit;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.exception.RpcException;
import com.rip.rpc.provider.ServiceProvider;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.shaded.com.google.common.util.concurrent.RateLimiter;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
public class RpcReqHandler {
    private final ServiceProvider serviceProvider;
    private static final Map<String, RateLimiter> RATE_LIMITER_MAP=new ConcurrentHashMap<>();

    public RpcReqHandler(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    @SneakyThrows
    public Object invoke(RpcReq rpcReq){
            String  rpcServiceName = rpcReq.rpcServiceName();
            Object service = serviceProvider.getService(rpcServiceName);

            log.debug("获取到对应服务：{}",service.getClass().getCanonicalName());

            Method method = service.getClass().getMethod(rpcReq.getMethodName(), rpcReq.getParamTypes());
            //Method 是 Java 反射 API 中用来描述“某个类的某个方法”的对象。

        Limit limit = method.getAnnotation(Limit.class);
        if(Objects.isNull(limit)){
            return method.invoke(service, rpcReq.getParams());
        }

        RateLimiter rateLimiter = RATE_LIMITER_MAP.computeIfAbsent(rpcServiceName, __ ->
            RateLimiter.create(limit.permitsPerSecond()));

        if(!rateLimiter.tryAcquire(limit.timeout(), TimeUnit.MILLISECONDS)){
            throw new RpcException("系统繁忙，稍后重试");
        }

        return method.invoke(service,rpcReq.getParams());

    }
}
