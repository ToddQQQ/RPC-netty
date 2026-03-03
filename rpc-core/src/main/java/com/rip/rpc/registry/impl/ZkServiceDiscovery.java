package com.rip.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.loadbalance.LoadBalance;
import com.rip.rpc.loadbalance.impl.RandomLoadBalance;
import com.rip.rpc.registry.ServiceDiscovery;
import com.rip.rpc.registry.zk.ZkClient;
import com.rip.rpc.util.IPUtils;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.List;

@Slf4j
public class ZkServiceDiscovery implements ServiceDiscovery {
    private final ZkClient zkClient;
    private final LoadBalance loadBalance;
    public ZkServiceDiscovery() {
        this(SingletonFactory.getInstance(ZkClient.class), SingletonFactory.getInstance(RandomLoadBalance.class));
    }
    public ZkServiceDiscovery(ZkClient zkClient,LoadBalance loadBalance) {
        this.zkClient = zkClient;
        this.loadBalance = SingletonFactory.getInstance(RandomLoadBalance.class);
    }

    @Override
    public InetSocketAddress lookupService(RpcReq rpcReq) {
        String path = RpcConstant.ZK_RPC_ROOT_PATH
                + StrUtil.SLASH
                +rpcReq.rpcServiceName();
        List<String> children = zkClient.getChildrenNode(path);

        String address = loadBalance.select(children,rpcReq);

        return IPUtils.toInetSocketAddress(address);
    }
}
