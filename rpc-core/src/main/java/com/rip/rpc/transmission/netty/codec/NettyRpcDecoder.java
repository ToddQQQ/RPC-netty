package com.rip.rpc.transmission.netty.codec;

import cn.hutool.core.util.ArrayUtil;
import com.rip.rpc.compress.Compress;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.dto.RpcMsg;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.enums.CompressType;
import com.rip.rpc.enums.MsgType;
import com.rip.rpc.enums.SerializeType;
import com.rip.rpc.enums.VersionType;
import com.rip.rpc.exception.RpcException;
import com.rip.rpc.serialize.Serializer;
import com.rip.rpc.spi.ExtensionFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
public class NettyRpcDecoder extends LengthFieldBasedFrameDecoder{
    public NettyRpcDecoder() {
        super(RpcConstant.REQ_MAX_LEN,5,4,-9,0);
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        if (frame == null) {
            return null;
        }
        try {
            return decodeFrame(frame);
        } finally {
            frame.release(); // 避免内存泄露
        }
    }

    private Object decodeFrame(ByteBuf byteBuf) {
        readAndCheckMagicCode(byteBuf);

        byte versionCode = byteBuf.readByte();
        VersionType version = VersionType.from(versionCode);

        int msgLen = byteBuf.readInt();

        byte msgTypeCode = byteBuf.readByte();
        MsgType msgType=MsgType.from(msgTypeCode);

        byte serializerTypeCode = byteBuf.readByte();
        SerializeType serializeType = SerializeType.from(serializerTypeCode);

        byte compressTypeCode = byteBuf.readByte();
        CompressType compressType = CompressType.from(compressTypeCode);

        int reqId = byteBuf.readInt();


        Object data = readData(byteBuf, msgLen - RpcConstant.REQ_HEAD_LEN, msgType, serializeType, compressType);
        return RpcMsg.builder()
                .reqId(reqId)
                .msgType(msgType)
                .version(version)
                .compressType(compressType)
                .serializeType(serializeType)
                .data(data)
                .build();


    }
    private void readAndCheckMagicCode(ByteBuf byteBuf){
        byte[] magicBytes=new byte[RpcConstant.NETTY_MAGIC_CODE.length];
        byteBuf.readBytes(magicBytes);

        if(!(ArrayUtil.equals(magicBytes,RpcConstant.NETTY_MAGIC_CODE))){
            throw new RpcException("MagicCode异常："+new String(magicBytes));
        }

    }
    private Object readData(ByteBuf byteBuf, int dataLen, MsgType msgType, SerializeType serializeType,
                            CompressType compressType){
        if(msgType.isReq()){
                return readData(byteBuf, dataLen, RpcReq.class, serializeType, compressType);
        }

           return  readData(byteBuf,dataLen, RpcResp.class, serializeType, compressType);

    }
    private <T> T readData(ByteBuf byteBuf, int dataLen, Class<T> clazz, SerializeType serializeType,
                           CompressType compressType){
        if(dataLen<=0){return null;}

        byte[] data = new byte[dataLen];
        byteBuf.readBytes(data);
        Compress compress = ExtensionFactory.getCompress(compressType);
        data=compress.decompress(data);

        Serializer serializer = ExtensionFactory.getSerializer(serializeType);
        return serializer.deserialize(data,clazz);

    }

    //    public NettyRpcDecoder(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength) {
//        super(maxFrameLength, lengthFieldOffset, lengthFieldLength);
//    }
}
