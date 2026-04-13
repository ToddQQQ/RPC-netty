package com.rip.rpc.cache;

import java.nio.charset.StandardCharsets;

public class CacheConstants {
    public static final byte[] NULL_MARKER =
            "__RPC_NULL__".getBytes(StandardCharsets.UTF_8);
}