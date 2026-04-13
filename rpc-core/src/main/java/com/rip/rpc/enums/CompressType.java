package com.rip.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.Arrays;
import java.util.Objects;

@Getter
@ToString
@AllArgsConstructor
public enum CompressType {
    GZIP((byte) 1, "gzip"),
    ;
    private final byte code;
    private final String desc;

    public static CompressType from(byte code){
        return Arrays.stream(values())
                .filter(o -> o.code==code)
                .findFirst()
                .orElseThrow(()->new IllegalArgumentException("code异常:"+code));
    }
    public static CompressType from(String desc) {
        String normalized = Objects.isNull(desc) ? null : desc.trim();
        return Arrays.stream(values())
                .filter(o -> Objects.equals(o.desc, normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown compress type: " + desc));
    }
}
