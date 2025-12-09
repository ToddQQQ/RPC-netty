package com.rip.server;

import com.rip.rpc.transmission.netty.server.NettyRpcServer;

public class Main {
    public static void main(String[] args) {
//        RpcServiceConfig config = new RpcServiceConfig(new UserServiceImpl());
//        RpcServer rpcServer = new SocketRpcServer();
//        rpcServer.publishService(config);
//
//        rpcServer.start();

/*MileStone11*/
        NettyRpcServer rpcServer = new NettyRpcServer();
        rpcServer.start();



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
