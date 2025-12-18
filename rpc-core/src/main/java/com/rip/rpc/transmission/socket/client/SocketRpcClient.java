package com.rip.rpc.transmission.socket.client;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.registry.ServiceDiscovery;
import com.rip.rpc.registry.impl.ZkServiceDiscovery;
import com.rip.rpc.transmission.RpcClient;
import lombok.extern.slf4j.Slf4j;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

@Slf4j
public class SocketRpcClient implements RpcClient {

    private final ServiceDiscovery serviceDiscovery;

    public SocketRpcClient() {
        this(SingletonFactory.getInstance(ZkServiceDiscovery.class));
    }

    public SocketRpcClient(ServiceDiscovery serviceDiscovery) {
        this.serviceDiscovery = serviceDiscovery;
    }

    @Override
    public Future<RpcResp<?>> sendReq(RpcReq rpcReq) {

        InetSocketAddress address = serviceDiscovery.lookupService(rpcReq);


        try(Socket socket = new Socket(address.getAddress(),address.getPort());){
            ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
            //基于这个 socket 的输出流，创建一个 ObjectOutputStream：
            //socket.getOutputStream()：拿到底层的字节流
            //ObjectOutputStream：在字节流外面包一层，方便写 Java 对象（它内部会做序列化）。
            outputStream.writeObject(rpcReq);
            //把你的 RpcReq 对象序列化为字节，然后写入 socket 输出流，通过网络发出去。
            //要求 RpcReq 实现 Serializable 接口
            outputStream.flush();
            //把缓冲区里的数据彻底冲到网络中，确保对端（服务器）能收到完整数据。
            ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
            Object o = inputStream.readObject();
            //阻塞等待，从网络中读取服务器返回的对象。
            //反序列化成一个 Java 对象，类型是 Object。
            return CompletableFuture.completedFuture((RpcResp<?>) o) ;
        }catch(Exception e){
            log.error("发送rpc请求失败",e);
        }


        return null;
    }

}
