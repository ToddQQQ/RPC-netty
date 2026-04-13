package com.rip.rpc.transmission;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;

import java.util.concurrent.Future;

;

public interface RpcClient {
    Future<RpcResp<?>> sendReq(RpcReq req);

    default void close() {
    }

}
