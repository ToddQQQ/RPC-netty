package com.rip.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor
public enum RpcRespStatus {
    SUCCESS(0, "success"),
    FAIL(9999,"fail"),
            ;


    private final int code;
    private final String msg;

//    RpcRespStatus(int code, String msg) {
//        this.code = code;
//        this.msg = msg;
//    }
    public static boolean  isSuccessful(Integer code) {
        return SUCCESS.getCode()==code;
    }
    public static boolean isFailed (Integer code) {
        return !isSuccessful(code);
    }

}
