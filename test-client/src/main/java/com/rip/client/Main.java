package com.rip.client;

import com.rip.api.User;
import com.rip.api.UserService;
import com.rip.client.utils.ProxyUtils;

import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        /*MileStone14*/
        UserService userService= ProxyUtils.getProxy(UserService.class);
        Scanner scanner=new Scanner(System.in);

        ExecutorService executorService= Executors.newFixedThreadPool(20);
        while(true){
            System.out.println("输入请求次数");
            int n = scanner.nextInt();
            System.out.println("输入id");
            long id = scanner.nextLong();
            for (int i = 0; i < n; i++) {
                executorService.execute(()->{
                    try {
                        User user = userService.getUser(id);
                        System.out.println(user);
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                });
            }
        }


        //16测试 注释掉
//        User user = userService.getUser(1L);
//        System.out.println(user);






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

