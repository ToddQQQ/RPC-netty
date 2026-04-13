package com.rip.rpc.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RpcConfig {
    private String serializer = "kryo";
    private String compress = "gzip";
    private String loadBalance = "random";
}
