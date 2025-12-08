package com.rip.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.registry.ServiceRegistry;
import com.rip.rpc.registry.zk.ZkClient;
import com.rip.rpc.util.IPUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.net.InetAddress;
import java.net.InetSocketAddress;
@Slf4j
public class ZkServiceRegistry implements ServiceRegistry {
    private final ZkClient zkClient;



    public ZkServiceRegistry() {
        this(SingletonFactory.getInstance(ZkClient.class));

    }

    public ZkServiceRegistry(ZkClient zkClient) {
        this.zkClient = zkClient;
    }

    @Override
    public void registerService (String rpcServiceName, InetSocketAddress address) {
        log.info("服务注册，rpcServiceName:{},address:{}",rpcServiceName,address);
        String path = RpcConstant.ZK_RPC_ROOT_PATH
                + StrUtil.SLASH
                +rpcServiceName
                +StrUtil.SLASH
                + IPUtils.toIpPort(address);
        zkClient.createPersistentNode(path);
    }
    @SneakyThrows
    @Override
    public void clearAll() {
        String host = InetAddress.getLocalHost().getHostAddress();
        int port=RpcConstant.SEVER_PORT;
        zkClient.clearAll(new InetSocketAddress(host,port));
    }
}
