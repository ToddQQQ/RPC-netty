package com.rip.rpc.loadbalance.impl;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.loadbalance.LoadBalance;

import java.util.List;

public class RoundLoadBalance implements LoadBalance {
    private int last = -1;

    @Override
    public String select(List<String> list, RpcReq rpcRe) {
        last++;
        last=last%list.size();

        return list.get(last);
    }
}
