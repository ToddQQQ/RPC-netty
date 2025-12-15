package com.rip.rpc.constant;

public class RpcConstant {
    public static final int SEVER_PORT =8888;


    public static final String ZK_IP = "127.0.0.1";
    public static final int ZK_PORT = 2181;
    public static final String ZK_RPC_ROOT_PATH= "/rip-rpc";


    public static final String NETTY_RPC_KEY="rpc_resp";



    public static final byte[] NETTY_MAGIC_CODE=new byte[]{(byte)'p',(byte)'r',(byte)'p',(byte)'c'};
    public static final int REQ_HEAD_LEN=16;
    public static final int REQ_MAX_LEN=1024*1024*8;
}
