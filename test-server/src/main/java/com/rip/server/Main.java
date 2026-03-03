package com.rip.server;

import cn.hutool.core.collection.ListUtil;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.loadbalance.LoadBalance;
import com.rip.rpc.loadbalance.impl.ConsistentHashLoadBalance;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        LoadBalance loadBalance = SingletonFactory.getInstance(ConsistentHashLoadBalance.class);
        List<String> list = ListUtil.of("ip1:port1", "ip2:port2", "ip3:port3");
        RpcReq rpcReq = new RpcReq().builder()
                .interfaceName("test")
                .group("group")
                .version("version")
                .build();
        for(int i = 0 ; i < 10;i++){
            String select = loadBalance.select(list,rpcReq);
            System.out.println(select);
        }





        /*常规
        RpcServiceConfig config = new RpcServiceConfig(new UserServiceImpl());
        RpcServer rpcServer = new NettyRpcServer();
        rpcServer.publishService(config);

        rpcServer.start();
        */

        /*MileStone19序列化测试
        Serializer serializer = SingletonFactory.getInstance(ProtostuffSerializer.class);
        RpcReq rpcReq = RpcReq.builder()
                .reqId("123123123")
                .interfaceName("qweq")
                .paramTypes(new Class<?>[]{String.class, Long.class})
                .build();
        byte[] data= serializer.serialize(rpcReq);
        RpcReq deserializedReq = serializer.deserialize(data, RpcReq.class);
        System.out.println(deserializedReq);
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
