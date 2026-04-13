package com.rip.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import com.rip.rpc.config.RpcConfig;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.loadbalance.LoadBalance;
import com.rip.rpc.registry.ServiceDiscovery;
import com.rip.rpc.registry.zk.ZkClient;
import com.rip.rpc.spi.ExtensionFactory;
import com.rip.rpc.util.ConfigUtils;
import com.rip.rpc.util.IPUtils;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Objects;

@Slf4j
public class ZkServiceDiscovery implements ServiceDiscovery {
    private final ZkClient zkClient;
    private final LoadBalance loadBalance;
    public ZkServiceDiscovery() {
        this(SingletonFactory.getInstance(ZkClient.class), loadBalanceFromConfig());
    }
    public ZkServiceDiscovery(ZkClient zkClient,LoadBalance loadBalance) {
        this.zkClient = zkClient;
        this.loadBalance = Objects.requireNonNull(loadBalance, "loadBalance");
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

    @Override
    public void close() {
        zkClient.close();
    }

    private static LoadBalance loadBalanceFromConfig() {
        RpcConfig rpcConfig = ConfigUtils.getRpcConfig();
        return ExtensionFactory.getLoadBalance(rpcConfig.getLoadBalance());
    }
}
