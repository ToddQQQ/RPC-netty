package com.rip.client;

import com.rip.api.User;
import com.rip.api.UserService;
import com.rip.client.utils.ProxyUtils;

public class RpcClientMain {
    public static void main(String[] args) {
        int exitCode = 0;
        try {
            UserService userService = ProxyUtils.getProxy(UserService.class);
            long userId = 42L;
            User first = userService.getUser(userId);
            System.out.println("first call result: " + first);
            User second = userService.getUser(userId);
            System.out.println("second call result: " + second);
        } catch (Exception e) {
            exitCode = 1;
            e.printStackTrace();
        } finally {
            ProxyUtils.shutdown();
            System.exit(exitCode);
        }
    }
}
