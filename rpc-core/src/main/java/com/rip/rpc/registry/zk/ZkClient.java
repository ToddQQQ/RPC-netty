package com.rip.rpc.registry.zk;

import cn.hutool.core.util.StrUtil;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.util.IPUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.RetryPolicy;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.PathChildrenCache;
import org.apache.curator.framework.recipes.cache.PathChildrenCacheListener;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class ZkClient {
    private static final int BASE_SLEEP_TIME = 1000;
    private static final int MAX_RETRIES = 3;
    private  final CuratorFramework client;


    //key 是/rip-rpc/rpcServiceName, value 为childrenNode[ip:port]
    private static final Map<String,List<String>> SERVICE_ADDRESS_CACHE = new ConcurrentHashMap<>();
    //            /rip-rpc/rpcServiceName/ip:port
    private static final Set<String> SERVICE_ADDRESS_SET = ConcurrentHashMap.newKeySet();

    public ZkClient(){
        this(RpcConstant.ZK_IP, RpcConstant.ZK_PORT);
    }
    public ZkClient(String hostname, int port){
        RetryPolicy retryPolicy = new ExponentialBackoffRetry(BASE_SLEEP_TIME, MAX_RETRIES);
        this.client= CuratorFrameworkFactory.builder()
                .connectString(hostname+ StrUtil.COLON+port)
                .retryPolicy(retryPolicy)
                .build();

        log.info("开始连接zk。。。");
        this.client.start();
        log.info("zk连接成功");
    }
    @SneakyThrows
    public void createPersistentNode(String path){


        if(StrUtil.isEmpty(path)){throw new IllegalArgumentException("path 为空");}

        if(SERVICE_ADDRESS_SET.contains(path)){
            log.info("该节点已存在：{}",path);
            return;
        }

        if(client.checkExists().forPath(path)!=null){
            SERVICE_ADDRESS_SET.add(path);
            log.info("该节点已存在：{}",path);
            return;
        }


        log.info("创建节点{}",path);
        client.create()
                .creatingParentsIfNeeded()
                .withMode(CreateMode.PERSISTENT)
                .forPath(path);
        SERVICE_ADDRESS_SET.add(path);
    }

    @SneakyThrows
    public List<String> getChildrenNode(String path){
        if(StrUtil.isEmpty(path)){throw new IllegalArgumentException("path 为空");}
        if(SERVICE_ADDRESS_CACHE.containsKey(path)){
            return SERVICE_ADDRESS_CACHE.get(path);
        }

        List<String> children = client.getChildren().forPath(path);
        SERVICE_ADDRESS_CACHE.put(path, children);
        watchNode(path);
        return children;
    }
    public void clearAll(InetSocketAddress address){
        if(Objects.isNull(address)){
            throw new IllegalArgumentException("address IS Null");
        }
        SERVICE_ADDRESS_SET.forEach(path->{
            if(path.endsWith(IPUtils.toIpPort(address))){
                log.debug("zk删除节点，{}",path);
                try {
                    client.delete().deletingChildrenIfNeeded().forPath(path);
                } catch (Exception e) {
                    log.error("zk删除失败，{}",path,e);
                }
            }
        });
    }
    @SneakyThrows
    private void watchNode(String path){
        PathChildrenCache pathChildrenCache = new PathChildrenCache(client, path, true);

// 给某个节点注册子节点监听器
        PathChildrenCacheListener pathChildrenCacheListener = (curClient, event) -> {
            List<String> children = curClient.getChildren().forPath(path);
            SERVICE_ADDRESS_CACHE.put(path, children);
        };

        pathChildrenCache.getListenable().addListener(pathChildrenCacheListener);
// 启动pathChildrenCache
        pathChildrenCache.start();

    }
    public void close() {
        client.close();
    }
}
