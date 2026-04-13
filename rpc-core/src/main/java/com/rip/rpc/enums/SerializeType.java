package com.rip.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.Arrays;
import java.util.Objects;

@Getter
@ToString
@AllArgsConstructor
public enum SerializeType {
    CUSTOM((byte) 0, "custom"),
    KRYO((byte) 1, "kryo"),
    HESSIAN((byte) 2, "hessian"),
    PROTOSTUFF((byte) 3, "protostuff"),
    ;

    private final byte code;
    private final String desc;

    public static SerializeType from(byte code) {
        return Arrays.stream(values())
                .filter(o -> o.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown serialize type code: " + code));
    }

    public static SerializeType from(String desc) {
        String normalized = Objects.isNull(desc) ? null : desc.trim();
        return Arrays.stream(values())
                .filter(o -> Objects.equals(o.desc, normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown serialize type: " + desc));
    }
}
