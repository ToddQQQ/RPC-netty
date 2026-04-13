package com.rip.client.discovery;

import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.registry.ServiceDiscovery;

import java.net.InetSocketAddress;

public class FixedServiceDiscovery implements ServiceDiscovery {
    private final InetSocketAddress address;

    public FixedServiceDiscovery() {
        this("127.0.0.1", RpcConstant.SEVER_PORT);
    }

    public FixedServiceDiscovery(String host, int port) {
        this.address = new InetSocketAddress(host, port);
    }

    @Override
    public InetSocketAddress lookupService(RpcReq rpcReq) {
        return address;
    }
}
