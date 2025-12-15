package com.rip.client;

import com.rip.api.User;
import com.rip.api.UserService;
import com.rip.client.utils.ProxyUtils;

public class Main {
    public static void main(String[] args) {
        /*MileStone14*/
        UserService userService= ProxyUtils.getProxy(UserService.class);
        User user = userService.getUser(1L);
        System.out.println(user);



//        /*MileStone14*/
//        UserService userService= ProxyUtils.getProxy(UserService.class);
//        ExecutorService executorService= Executors.newFixedThreadPool(10);
//        for(int i =0;i<10;i++){
//            executorService.execute(()->{
//                User user = userService.getUser(1L);
//                System.out.println(user);
//            });
//        }



//        /*MileStone11-14*/
//        RpcClient rpcClient = new NettyRpcClient();
//        RpcResp<?> rpcResp = rpcClient.sendReq(RpcReq.builder().interfaceName("请求数据").build());
//        System.out.println("resp = " + rpcResp);
//        /*MileStone11*/

    }
}

