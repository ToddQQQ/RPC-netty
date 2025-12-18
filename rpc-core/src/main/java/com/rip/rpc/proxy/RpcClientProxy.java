package com.rip.rpc.proxy;

import cn.hutool.core.util.IdUtil;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.rip.rpc.annotation.Breaker;
import com.rip.rpc.annotation.Retry;
import com.rip.rpc.breaker.CircuitBreaker;
import com.rip.rpc.breaker.CircuitBreakerManager;
import com.rip.rpc.config.RpcServiceConfig;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.enums.RpcRespStatus;
import com.rip.rpc.exception.RpcException;
import com.rip.rpc.transmission.RpcClient;
import lombok.SneakyThrows;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class RpcClientProxy implements InvocationHandler {
    //InvocationHandler 是 JDK 动态代理的核心接口
    //只要实现了它，所有通过这个代理调用的方法，最终都会被转发 invoke 里。
    private final RpcClient rpcClient;
    private final RpcServiceConfig config;
    public RpcClientProxy(RpcClient rpcClient) {
       this(rpcClient, new RpcServiceConfig());
    }
    public RpcClientProxy(RpcClient rpcClient,RpcServiceConfig config) {
        this.rpcClient = rpcClient;
        this.config=config;
    }
@SuppressWarnings("unchecked")
    public<T> T getProxy(Class<T> clazz){
        //基于当前这个 target，生成一个实现同样接口的代理对象；
        //这个代理对象的方法执行都由（这个 InvocationHandler）接管。
        return (T) Proxy.newProxyInstance(
                clazz.getClassLoader(),
                new Class[]{clazz},
                this);
    }
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws
            //proxy 是生成对象，method是拦截方法，args是传入的参数
            Throwable {
                RpcReq rpcReq = RpcReq.builder()
                                    .reqId(IdUtil.fastSimpleUUID())
                                    .interfaceName(method.getDeclaringClass().getCanonicalName())
                                    .methodName(method.getName())
                                    .params(args)
                                    .paramTypes(method.getParameterTypes())
                                    .version(config.getVersion())
                                    .group(config.getGroup())
                                    .build();

        Breaker breaker = method.getAnnotation(Breaker.class);

        if(Objects.isNull(breaker)){
            return sendReqWithRetry(rpcReq,method);
        }

        CircuitBreaker circuitBreaker = CircuitBreakerManager.get(rpcReq.rpcServiceName(), breaker);
        if(!circuitBreaker.canReq()){
            throw new RpcException("已被熔断处理");
        }

        try {
            Object o = sendReqWithRetry(rpcReq, method);
            circuitBreaker.success();
            return o;
        } catch (Exception e) {
            circuitBreaker.fail();
            throw e;
        }
    }


            @SneakyThrows
            private Object sendReqWithRetry(RpcReq rpcReq,Method method){
                Retry retry = method.getAnnotation(Retry.class);
                if(Objects.isNull(retry)){
                    return sendReq(rpcReq);
                }

                Retryer<Object> retryer = RetryerBuilder.<Object>newBuilder()
                        .retryIfExceptionOfType(retry.value())
                        .withStopStrategy(StopStrategies.stopAfterAttempt(retry.maxAttempts()))
                        .withWaitStrategy(WaitStrategies.fixedWait(retry.delay(), TimeUnit.MICROSECONDS))
                        .build();

                return retryer.call(()->sendReq(rpcReq));
        }







            @SneakyThrows
            private Object sendReq(RpcReq rpcReq){
                Future<RpcResp<?>> future= rpcClient.sendReq(rpcReq);
                RpcResp<?> rpcResp = future.get();
                check(rpcReq,rpcResp);

                return rpcResp.getData();
            }

            private void check(RpcReq req, RpcResp<?> rpcResp) {
                if(Objects.isNull(rpcResp)){
                    throw new RpcException("rpc resp is 空");
                }
                if(!Objects.equals(req.getReqId(),rpcResp.getReqId())){
                    throw new RpcException("请求和响应的id不一致");
                }
                if(RpcRespStatus.isFailed(rpcResp.getCode())){
                    throw new RpcException("响应值为失败："+rpcResp.getMsg());
                }
            }
}

//RpcClientProxy 通过实现 JDK 的 InvocationHandler，实现了一套基于接口的动态代理机制。
//通过 Proxy.newProxyInstance，它在运行时生成一个实现相同接口的代理类，并将所有方法调用统一路由到 invoke() 方法，在这里你可以在调用目标方法前后织入逻辑，或者改为发起 RPC 请求。
//调用 userService.getUser(1L) 实际上会调用到 RpcClientProxy.invoke()，这正是 AOP 的核心思想：在运行时动态增强方法调用。
