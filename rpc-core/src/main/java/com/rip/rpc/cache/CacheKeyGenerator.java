package com.rip.rpc.cache;

import com.rip.rpc.dto.RpcReq;

import java.lang.reflect.Method;
import java.util.Arrays;

public class CacheKeyGenerator {

    public static String genKey(RpcReq req, Method method, Object[] args){
        String service = req.rpcServiceName();
        int argsHash = Arrays.deepHashCode(args);
        return "rpc:" + service + ":" + argsHash;
    }
}
