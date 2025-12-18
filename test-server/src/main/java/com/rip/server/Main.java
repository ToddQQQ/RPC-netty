package com.rip.server;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.serialize.Serializer;
import com.rip.rpc.serialize.impl.ProtostuffSerializer;

public class Main {
    public static void main(String[] args) {
        Serializer serializer = SingletonFactory.getInstance(ProtostuffSerializer.class);
        RpcReq rpcReq = RpcReq.builder()
                .reqId("123123123")
                .interfaceName("qweq")
                .paramTypes(new Class<?>[]{String.class, Long.class})
                .build();
        byte[] data= serializer.serialize(rpcReq);
        RpcReq deserializedReq = serializer.deserialize(data, RpcReq.class);
        System.out.println(deserializedReq);


        /*MileStone14
        RpcServiceConfig config = new RpcServiceConfig(new UserServiceImpl());
        RpcServer rpcServer = new NettyRpcServer();
        rpcServer.publishService(config);

        rpcServer.start();
        */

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
