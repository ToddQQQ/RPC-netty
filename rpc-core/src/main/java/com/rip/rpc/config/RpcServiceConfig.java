package com.rip.rpc.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RpcServiceConfig {
    private String version="";
    private String group="";
    private Object service;
    public RpcServiceConfig(Object service) {
        this.service = service;
    }
    public List<String> rpcServiceNames(){
        return interfaceNames().stream()
                //interfaceNames()它返回的是 当前这个 service 对象实现的所有接口的“完整类名列表”
                .map( interfaceName-> interfaceName+getVersion()+getGroup())
                .collect(Collectors.toList());
    }
    private List<String> interfaceNames(){
        return  Arrays.stream(service.getClass().getInterfaces())
                .map(Class::getCanonicalName)
                .collect(Collectors.toList());
    }
    //public static void main(String )
}
