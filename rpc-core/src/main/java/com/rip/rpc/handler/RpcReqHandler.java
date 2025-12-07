package com.rip.rpc.handler;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.provider.ServiceProvider;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Method;

@Slf4j
public class RpcReqHandler {
    private final ServiceProvider serviceProvider;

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
            return method.invoke(service,rpcReq.getParams());

    }
}
