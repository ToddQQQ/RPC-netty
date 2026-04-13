package com.rip.rpc.util;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.StrUtil;
import com.rip.rpc.config.RpcConfig;

import java.io.InputStream;
import java.util.Properties;

public final class ConfigUtils {
    private static final String CONFIG_FILE_NAME = "rpc-config.properties";
    private static volatile RpcConfig rpcConfig;

    private ConfigUtils() {
    }

    public static RpcConfig getRpcConfig() {
        RpcConfig local = rpcConfig;
        if (local != null) {
            return local;
        }

        synchronized (ConfigUtils.class) {
            if (rpcConfig == null) {
                rpcConfig = loadConfig();
            }
            return rpcConfig;
        }
    }

    private static RpcConfig loadConfig() {
        RpcConfig config = new RpcConfig();
        if (ResourceUtil.getResource(CONFIG_FILE_NAME) == null) {
            return config;
        }

        Properties properties = new Properties();
        try (InputStream inputStream = ResourceUtil.getStream(CONFIG_FILE_NAME)) {
            properties.load(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load " + CONFIG_FILE_NAME, e);
        }

        String serializer = properties.getProperty("serializer");
        if (StrUtil.isNotBlank(serializer)) {
            config.setSerializer(serializer.trim());
        }

        String compress = properties.getProperty("compress");
        if (StrUtil.isNotBlank(compress)) {
            config.setCompress(compress.trim());
        }

        String loadBalance = properties.getProperty("loadBalance");
        if (StrUtil.isNotBlank(loadBalance)) {
            config.setLoadBalance(loadBalance.trim());
        }

        return config;
    }
}
