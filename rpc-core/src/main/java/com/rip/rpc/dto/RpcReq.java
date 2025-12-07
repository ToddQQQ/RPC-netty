package com.rip.rpc.dto;


import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class RpcReq implements Serializable {
    private static final long serialVersionUID = 1L;
    private String reqId;
    private String interfaceName;
    private String methodName;
    private Object [] params;
    private Class<?>[] paramTypes;
    private String version;
    private String group;
    //UserService->UserServiceImpl1.getUser();
    //            ->UserServiceImpl2.getUser();
    //             ->CommonUserServiceImpl1.getUser();
    //            ->AdminUserServiceImpl2.getUser();
    public String rpcServiceName(){
        return getInterfaceName()
                +StrUtil.blankToDefault(getVersion(),StrUtil.EMPTY)
                +StrUtil.blankToDefault(getGroup(),StrUtil.EMPTY);
    }
}
