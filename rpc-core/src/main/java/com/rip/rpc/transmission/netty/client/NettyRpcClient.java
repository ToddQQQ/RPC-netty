package com.rip.rpc.transmission.netty.client;

import com.rip.rpc.config.RpcConfig;
import com.rip.rpc.dto.RpcMsg;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.enums.CompressType;
import com.rip.rpc.enums.MsgType;
import com.rip.rpc.enums.SerializeType;
import com.rip.rpc.enums.VersionType;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.registry.ServiceDiscovery;
import com.rip.rpc.registry.impl.ZkServiceDiscovery;
import com.rip.rpc.transmission.RpcClient;
import com.rip.rpc.transmission.netty.codec.NettyRpcDecoder;
import com.rip.rpc.transmission.netty.codec.NettyRpcEncoder;
import com.rip.rpc.util.ConfigUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Slf4j
public class NettyRpcClient implements RpcClient {
    private static final Bootstrap bootstrap;
    private static final EventLoopGroup EVENT_LOOP_GROUP;
    private static final int CONNECT_TIMEOUT_MILLIS =5000;
    //private static final AtomicInteger ID_GEN= new AtomicInteger(0);
    private final ServiceDiscovery serviceDiscovery;
    private final ChannelPool channelPool;
    private final RpcConfig rpcConfig;

    public NettyRpcClient() {
        this(SingletonFactory.getInstance(ZkServiceDiscovery.class), ConfigUtils.getRpcConfig());
    }

    public NettyRpcClient(ServiceDiscovery serviceDiscovery) {
        this(serviceDiscovery, ConfigUtils.getRpcConfig());
    }

    public NettyRpcClient(ServiceDiscovery serviceDiscovery, RpcConfig rpcConfig) {
        this.serviceDiscovery = serviceDiscovery;
        this.channelPool = SingletonFactory.getInstance(ChannelPool.class);
        this.rpcConfig = rpcConfig;
    }

    static{
        EVENT_LOOP_GROUP = new NioEventLoopGroup();
        bootstrap = new Bootstrap();
        bootstrap.group(EVENT_LOOP_GROUP)
                .channel(NioSocketChannel.class)
                .handler(new LoggingHandler(LogLevel.INFO))
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, CONNECT_TIMEOUT_MILLIS)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel channel) throws Exception {
                        channel.pipeline().addLast(new IdleStateHandler(0, 5,
                        0, TimeUnit.SECONDS));
                        channel.pipeline().addLast(new NettyRpcDecoder());
                        channel.pipeline().addLast(new NettyRpcEncoder());
                        channel.pipeline().addLast(new NettyRpcClientHandler());
                    }
                });

    }

    @SneakyThrows
    @Override
    public Future<RpcResp<?>> sendReq(RpcReq req) {
        CompletableFuture<RpcResp<?>> cf = new CompletableFuture<>();
        UnprocessedRpcReq.put(req.getReqId(),cf);


        InetSocketAddress address = serviceDiscovery.lookupService(req);

        Channel channel = channelPool.get(address,()->connect(address));//同步地连接服务器
        log.info("netty rpc client连接到:{}",address);
        //Channel channel = channelFuture.channel();
        //String interfaceName = req.getInterfaceName();


        RpcMsg rpcMsg = RpcMsg.builder()
                .version(VersionType.VERSION1)
                .serializeType(SerializeType.from(rpcConfig.getSerializer()))
                .compressType(CompressType.from(rpcConfig.getCompress()))
                .msgType(MsgType.RPC_REQ)
                .data(req)
                .build();

        // chat
        // channel.writeAndFlush(rpcMsg).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
        /*MileStone 15 移除
        channel.writeAndFlush(rpcMsg).addListener(f -> {
            if (f.isSuccess()) {
                log.info("client write success, reqId={}", rpcMsg.getReqId());
            } else {
                log.error("client write failed", f.cause());
                channel.close();
            }
        });

        //阻塞等待，直到关闭
        channel.closeFuture();
        //获得服务端响应地数据
        AttributeKey<RpcResp<?>> key = AttributeKey.valueOf(RpcConstant.NETTY_RPC_KEY);
         */

        channel.writeAndFlush(rpcMsg)
                .addListener((ChannelFutureListener)listener ->{
                    if(!listener.isSuccess()){
                        listener.channel().close();
                        cf.completeExceptionally(listener.cause());
                    }
                } );

        return cf;
    }
    private Channel connect (InetSocketAddress address) {
        try {
            return bootstrap.connect(address).sync().channel();
        } catch (InterruptedException e) {
            log.error("连接到远程服务器失败", e);
            throw new RuntimeException(e);
        }
    }
    @Override
    public void close() {
        channelPool.closeAll();
        serviceDiscovery.close();
        EVENT_LOOP_GROUP.shutdownGracefully().syncUninterruptibly();
    }
}





