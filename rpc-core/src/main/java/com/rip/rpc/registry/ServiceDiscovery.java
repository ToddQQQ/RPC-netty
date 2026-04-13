package com.rip.rpc.registry;

import com.rip.rpc.dto.RpcReq;

import java.net.InetSocketAddress;

public interface ServiceDiscovery {
    InetSocketAddress lookupService (RpcReq rpcReq);

    default void close() {
    }
}
