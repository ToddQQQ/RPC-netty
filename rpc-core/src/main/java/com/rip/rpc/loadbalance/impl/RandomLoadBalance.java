package com.rip.rpc.loadbalance.impl;

import cn.hutool.core.util.RandomUtil;
import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.loadbalance.LoadBalance;

import java.util.List;

public class RandomLoadBalance implements LoadBalance {
    @Override
    public String select(List<String> list, RpcReq rpcRe) {
        return RandomUtil.randomEle(list);
    }
}
