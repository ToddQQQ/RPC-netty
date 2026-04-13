package com.rip.server;

import com.rip.rpc.config.RpcServiceConfig;
import com.rip.rpc.transmission.RpcServer;
import com.rip.rpc.transmission.netty.server.NettyRpcServer;
import com.rip.server.service.UserServiceImpl;

public class RpcServerMain {
    public static void main(String[] args) {
        RpcServer rpcServer = new NettyRpcServer();
        rpcServer.publishService(new RpcServiceConfig(new UserServiceImpl()));
        rpcServer.start();
    }
}
