package com.rip.client;

import com.rip.api.User;
import com.rip.api.UserService;
import com.rip.client.discovery.FixedServiceDiscovery;
import com.rip.rpc.proxy.RpcClientProxy;
import com.rip.rpc.transmission.RpcClient;
import com.rip.rpc.transmission.netty.client.NettyRpcClient;
import com.rip.rpc.util.ConfigUtils;

public class LocalClientMain {
    public static void main(String[] args) {
        RpcClient rpcClient = new NettyRpcClient(new FixedServiceDiscovery(), ConfigUtils.getRpcConfig());
        RpcClientProxy rpcClientProxy = new RpcClientProxy(rpcClient);
        UserService userService = rpcClientProxy.getProxy(UserService.class);

        User user = userService.getUser(1L);
        System.out.println("local rpc result: " + user);
    }
}
