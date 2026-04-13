package com.rip.rpc.transmission.netty.server;

import com.rip.rpc.config.RpcConfig;
import com.rip.rpc.dto.RpcMsg;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.enums.CompressType;
import com.rip.rpc.enums.MsgType;
import com.rip.rpc.enums.SerializeType;
import com.rip.rpc.enums.VersionType;
import com.rip.rpc.handler.RpcReqHandler;
import com.rip.rpc.provider.ServiceProvider;
import com.rip.rpc.util.ConfigUtils;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NettyRpcServerHandler extends SimpleChannelInboundHandler <RpcMsg>{
    private static final RpcConfig RPC_CONFIG = ConfigUtils.getRpcConfig();
    private final RpcReqHandler rpcReqHandler;

    public NettyRpcServerHandler(ServiceProvider serviceProvider) {
        this.rpcReqHandler = new RpcReqHandler(serviceProvider);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMsg rpcMsg) throws Exception {
        log.debug("接收到客户端请求：{}",rpcMsg);

        MsgType msgType;
        Object data;
        SerializeType serializeType = rpcMsg.getSerializeType() == null
                ? SerializeType.from(RPC_CONFIG.getSerializer()) : rpcMsg.getSerializeType();
        CompressType compressType = rpcMsg.getCompressType() == null
                ? CompressType.from(RPC_CONFIG.getCompress()) : rpcMsg.getCompressType();

        if(rpcMsg.getMsgType().isHeartbeat()){
            msgType = MsgType.HEARTBEAT_RESP;
            data = null;
        }else{
            msgType = MsgType.RPC_RESP;
            RpcReq rpcReq = (RpcReq)rpcMsg.getData();
            data=handleRpcReq(rpcReq);
        }

        RpcMsg msg = RpcMsg.builder()
                .reqId(rpcMsg.getReqId())
                .version(VersionType.VERSION1)
                .msgType(msgType)
                .compressType(compressType)
                .serializeType(serializeType)
                        .data(data)
                                .build();
        ctx.channel()
                .writeAndFlush(msg)
                .addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        boolean isNeedClose = evt instanceof IdleStateEvent &&
                ((IdleStateEvent)evt).state() == IdleState.READER_IDLE;

        if(!isNeedClose){
            super.userEventTriggered(ctx, evt);
            return;
        }
        log.debug("服务端长时间没有收到客户端心跳，关闭channel,addr:{}",ctx.channel().remoteAddress());
        ctx.channel().close();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("服务端异常",cause);
        ctx.close();
    }

    public RpcResp<?> handleRpcReq(RpcReq rpcReq){
        try {
            Object object = rpcReqHandler.invoke(rpcReq);
            return RpcResp.success(rpcReq.getReqId(), object);
        } catch (Exception e) {
            log.info("调用失败,",e);

            return RpcResp.fail(rpcReq.getReqId(), e.getMessage());
        }

    }
}
