package com.rip.rpc.transmission.netty.client;

import com.rip.rpc.config.RpcConfig;
import com.rip.rpc.dto.RpcMsg;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.enums.CompressType;
import com.rip.rpc.enums.MsgType;
import com.rip.rpc.enums.SerializeType;
import com.rip.rpc.enums.VersionType;
import com.rip.rpc.util.ConfigUtils;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NettyRpcClientHandler extends SimpleChannelInboundHandler<RpcMsg> {
    private static final RpcConfig RPC_CONFIG = ConfigUtils.getRpcConfig();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMsg rpcMsg) throws Exception {
        if(rpcMsg.getMsgType().isHeartbeat()){
            log.debug("收到服务端心跳：{}",rpcMsg);
            return;
        }

        log.debug("收到服务端数据：{}",rpcMsg);
        RpcResp<?> rpcResp = (RpcResp<?>) rpcMsg.getData();
        /* MileStone 15 moved
        AttributeKey<RpcResp<?>> key = AttributeKey.valueOf(RpcConstant.NETTY_RPC_KEY);
        ctx.channel().attr(key).set(rpcResp);
        ctx.channel().close();
        */
        UnprocessedRpcReq.complete(rpcResp);
    }


    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        boolean isNeedHeartBeat = evt instanceof IdleStateEvent &&
                ((IdleStateEvent)evt).state() == IdleState.WRITER_IDLE;

        if(!isNeedHeartBeat){
            super.userEventTriggered(ctx, evt);
            return;
        }

        RpcMsg rpcMsg = RpcMsg.builder()
                .version(VersionType.VERSION1)
                .serializeType(SerializeType.from(RPC_CONFIG.getSerializer()))
                .compressType(CompressType.from(RPC_CONFIG.getCompress()))
                .msgType(MsgType.HEARTBEAT_REQ)
                .build();
        log.debug("客户端发送心跳,{}",rpcMsg);
        ctx.writeAndFlush(rpcMsg)
                .addListener(ChannelFutureListener.CLOSE_ON_FAILURE);

    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("服务端发生异常",cause);
        ctx.close();
    }
}
