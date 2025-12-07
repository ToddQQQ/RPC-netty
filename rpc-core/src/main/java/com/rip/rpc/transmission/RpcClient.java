package com.rip.rpc.transmission;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;

public interface RpcClient {
    RpcResp<?> sendReq(RpcReq req);

}
