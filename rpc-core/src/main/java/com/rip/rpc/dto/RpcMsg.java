package com.rip.rpc.dto;

import com.rip.rpc.enums.CompressType;
import com.rip.rpc.enums.MsgType;
import com.rip.rpc.enums.SerializeType;
import com.rip.rpc.enums.VersionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RpcMsg implements Serializable {
    private static final long serialVersionUID= 1L;


    private Integer reqId;
    private VersionType version;
    private MsgType msgType;
    private SerializeType serializeType;
    private CompressType compressType;
    private Object data;


}
