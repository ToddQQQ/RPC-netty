package com.rip.rpc.spi;

import cn.hutool.core.util.StrUtil;
import com.rip.rpc.compress.Compress;
import com.rip.rpc.enums.CompressType;
import com.rip.rpc.enums.SerializeType;
import com.rip.rpc.loadbalance.LoadBalance;
import com.rip.rpc.serialize.Serializer;

public final class ExtensionFactory {
    private static final CustomLoader<Serializer> SERIALIZER_LOADER = CustomLoader.getLoader(Serializer.class);
    private static final CustomLoader<Compress> COMPRESS_LOADER = CustomLoader.getLoader(Compress.class);
    private static final CustomLoader<LoadBalance> LOAD_BALANCE_LOADER = CustomLoader.getLoader(LoadBalance.class);

    private ExtensionFactory() {
    }

    public static Serializer getSerializer(String name) {
        return getExtension(SERIALIZER_LOADER, name, "serializer");
    }

    public static Serializer getSerializer(SerializeType serializeType) {
        return getSerializer(serializeType.getDesc());
    }

    public static Compress getCompress(String name) {
        return getExtension(COMPRESS_LOADER, name, "compress");
    }

    public static Compress getCompress(CompressType compressType) {
        return getCompress(compressType.getDesc());
    }

    public static LoadBalance getLoadBalance(String name) {
        return getExtension(LOAD_BALANCE_LOADER, name, "loadBalance");
    }

    private static <T> T getExtension(CustomLoader<T> loader, String name, String typeName) {
        if (StrUtil.isBlank(name)) {
            throw new IllegalArgumentException(typeName + " name must not be blank");
        }
        return loader.get(name.trim());
    }
}
