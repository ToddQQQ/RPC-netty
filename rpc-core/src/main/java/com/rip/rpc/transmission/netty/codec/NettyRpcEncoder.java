package com.rip.rpc.transmission.netty.codec;

import com.rip.rpc.compress.Compress;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.dto.RpcMsg;
import com.rip.rpc.serialize.Serializer;
import com.rip.rpc.spi.ExtensionFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class NettyRpcEncoder extends MessageToByteEncoder<RpcMsg> {
    private static final AtomicInteger ID_GEN= new AtomicInteger(0);
    @Override
    protected void encode(ChannelHandlerContext ctx, RpcMsg rpcMsg, ByteBuf byteBuf) throws Exception {
        byteBuf.writeBytes(RpcConstant.NETTY_MAGIC_CODE);
        byteBuf.writeByte(rpcMsg.getVersion().getCode());
        //往右挪动4位，给报文长度挪出空间
        byteBuf.writerIndex(byteBuf.writerIndex()+4);

        byteBuf.writeByte(rpcMsg.getMsgType().getCode());
        byteBuf.writeByte(rpcMsg.getSerializeType().getCode());
        byteBuf.writeByte(rpcMsg.getCompressType().getCode());
        byteBuf.writeInt(ID_GEN.getAndIncrement());
        //请求体？
        int msgLen=RpcConstant.REQ_HEAD_LEN;
        if(!rpcMsg.getMsgType().isHeartbeat() && !Objects.isNull(rpcMsg.getData())){
            byte[] data = data2Bytes(rpcMsg);
            byteBuf.writeBytes(data);
            msgLen+=data.length;
        }
        int curIdx = byteBuf.writerIndex();
        byteBuf.writerIndex(curIdx-msgLen+RpcConstant.NETTY_MAGIC_CODE.length+1);
        byteBuf.writeInt(msgLen);
        byteBuf.writerIndex(curIdx);
    }
    private byte[] data2Bytes(RpcMsg rpcMsg){
        //获取序列化和数据压缩类型
//        rpcMsg.getSerializeType();
//        rpcMsg.getCompressType();
        Serializer serializer = ExtensionFactory.getSerializer(rpcMsg.getSerializeType());
        byte[] data = serializer.serialize(rpcMsg.getData());

        Compress compress = ExtensionFactory.getCompress(rpcMsg.getCompressType());

        return compress.compress(data);


    }
}
