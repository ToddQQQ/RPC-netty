package com.rip.client;
import com.rip.api.User;
import com.rip.api.UserService;
//import com.rip.client.utils.ProxyUtils;
import com.rip.client.utils.ProxyUtils;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.proxy.RpcClientProxy;
import com.rip.rpc.transmission.RpcClient ;
import com.rip.rpc.transmission.socket.client.SocketRpcClient;
import com.rip.rpc.util.ThreadPoolUtils;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

public class Main {
    public static void main(String[] args) {
        UserService userService= ProxyUtils.getProxy(UserService.class);
        User user = userService.getUser(1L);
        System.out.println(user);
    }
}

