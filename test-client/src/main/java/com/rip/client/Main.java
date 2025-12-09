package com.rip.client;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.transmission.netty.client.NettyRpcClient;

public class Main {
    public static void main(String[] args) {
//        UserService userService= ProxyUtils.getProxy(UserService.class);
//        ExecutorService executorService= Executors.newFixedThreadPool(10);
//        for(int i =0;i<10;i++){
//            executorService.execute(()->{
//                User user = userService.getUser(1L);
//                System.out.println(user);
//            });
//        }
        /*MileStone11*/
        NettyRpcClient rpcClient = new NettyRpcClient();
        RpcResp<?> rpcResp = rpcClient.sendReq(RpcReq.builder().interfaceName("请求数据").build());
        /*MileStone11*/

    }
}

