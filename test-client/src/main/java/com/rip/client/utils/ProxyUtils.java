package com.rip.client.utils;

import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.proxy.RpcClientProxy;
import com.rip.rpc.transmission.RpcClient;
import com.rip.rpc.transmission.socket.client.SocketRpcClient;

public class ProxyUtils {
    private static final RpcClient rpcClient = SingletonFactory.getInstance(SocketRpcClient.class);
    private static final RpcClientProxy rpcClientProxy = new RpcClientProxy(rpcClient);

    public static <T> T getProxy(Class<T> clazz) {
        return rpcClientProxy.getProxy(clazz);
    }
}
