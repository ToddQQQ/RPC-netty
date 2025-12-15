package com.rip.rpc.provider.impl;

import cn.hutool.core.util.StrUtil;
import com.rip.rpc.config.RpcServiceConfig;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.provider.ServiceProvider;
import com.rip.rpc.registry.ServiceRegistry;
import com.rip.rpc.registry.impl.ZkServiceRegistry;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
@Slf4j
public class ZkServiceProvider implements ServiceProvider {
    private final Map<String,Object> SERVICE_CACHE= new HashMap<>();
    private final ServiceRegistry serviceRegistry;

    public ZkServiceProvider() {
        this(SingletonFactory.getInstance(ZkServiceRegistry.class));
    }

    public ZkServiceProvider(ServiceRegistry serviceRegistry) {
        this.serviceRegistry = serviceRegistry;
    }

    @Override
    public void publishService(RpcServiceConfig config) {
        config.rpcServiceNames()
                .forEach(
                    rpcServiceName ->publishService(rpcServiceName,config.getService())
                );
    }

    @Override
    public Object getService(String rpcServiceName) {
        if(StrUtil.isEmpty(rpcServiceName)){
            throw new IllegalArgumentException("rpcServiceName 为空");
        }
        if(!SERVICE_CACHE.containsKey(rpcServiceName)){
            throw new IllegalArgumentException("rpcServiceName未注册:"+rpcServiceName);
        }
        return SERVICE_CACHE.get(rpcServiceName);
    }
    @SneakyThrows
    private void publishService(String rpcServiceName, Object service){

        String host = InetAddress.getLocalHost().getHostAddress();
        int port = RpcConstant.SEVER_PORT;
        InetSocketAddress address = new InetSocketAddress(host,port);
        serviceRegistry.registerService(rpcServiceName,address);
        log.info("注册服务，{}, address{}",rpcServiceName,address);
        SERVICE_CACHE.put(rpcServiceName,service);
    }
}
