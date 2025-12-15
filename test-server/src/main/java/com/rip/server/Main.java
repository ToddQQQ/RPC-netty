package com.rip.server;

import com.rip.rpc.config.RpcServiceConfig;
import com.rip.rpc.transmission.RpcServer;
import com.rip.rpc.transmission.netty.server.NettyRpcServer;
import com.rip.server.service.UserServiceImpl;

public class Main {
    public static void main(String[] args) {
        /*MileStone14*/
        RpcServiceConfig config = new RpcServiceConfig(new UserServiceImpl());
        RpcServer rpcServer = new NettyRpcServer();
        rpcServer.publishService(config);

        rpcServer.start();

/*MileStone11*/
//        RpcServer rpcServer = new NettyRpcServer();
//        rpcServer.start();

/*MileStone11*/

////        UserServiceImpl userServiceImpl = new UserServiceImpl();
////       RpcServiceConfig rpcServiceConfig = new RpcServiceConfig("1.0.0","common",userServiceImpl);
////       System.out.println(rpcServiceConfig.rpcServiceNames());
//        RpcClientProxy rpcClientProxy = new RpcClientProxy(new UserServiceImpl());
//        UserService userService = rpcClientProxy.getProxy();
//        User user = userService.getUser(1L);
//        System.out.println(user);

    }
}
