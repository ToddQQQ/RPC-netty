package com.rip.rpc.transmission;

import com.rip.rpc.config.RpcServiceConfig;

public interface RpcServer {
    void start();
    void publishService(RpcServiceConfig config);
}
