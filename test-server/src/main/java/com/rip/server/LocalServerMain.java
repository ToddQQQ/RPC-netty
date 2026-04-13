package com.rip.server;

import com.rip.rpc.config.RpcServiceConfig;
import com.rip.rpc.provider.ServiceProvider;
import com.rip.rpc.provider.impl.SimpleServiceProvider;
import com.rip.rpc.transmission.RpcServer;
import com.rip.rpc.transmission.netty.server.NettyRpcServer;
import com.rip.server.service.UserServiceImpl;

public class LocalServerMain {
    public static void main(String[] args) {
        ServiceProvider serviceProvider = new SimpleServiceProvider();
        RpcServer rpcServer = new NettyRpcServer(serviceProvider);
        rpcServer.publishService(new RpcServiceConfig(new UserServiceImpl()));
        rpcServer.start();
    }
}
