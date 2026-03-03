package com.rip.rpc.loadbalance;

import com.rip.rpc.dto.RpcReq;

import java.util.List;

public interface LoadBalance {
    public String select(List<String> list, RpcReq rpcReq);
}
