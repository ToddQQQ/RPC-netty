package com.rip.client.utils;

import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.proxy.RpcClientProxy;
import com.rip.rpc.transmission.RpcClient;
import com.rip.rpc.transmission.netty.client.NettyRpcClient;

public class ProxyUtils {
    private static final RpcClient rpcClient = SingletonFactory.getInstance(NettyRpcClient.class);
    private static final RpcClientProxy rpcClientProxy = new RpcClientProxy(rpcClient);

    public static <T> T getProxy(Class<T> clazz) {
        return rpcClientProxy.getProxy(clazz);
    }

    public static void shutdown() {
        rpcClient.close();
    }
}
