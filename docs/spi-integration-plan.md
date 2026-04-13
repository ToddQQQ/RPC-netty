# SPI Integration Plan

## Goal

Integrate the existing custom SPI mechanism into the runtime path so that serialization, compression, and load balancing are selected by configuration and protocol metadata instead of hard-coded implementations.

## Current State

The project already has the foundations of a custom SPI:

- `CustomLoader` can load implementations from `META-INF/Socketrpcc/<fully-qualified-interface-name>`.
- `Serializer` and `LoadBalance` already have SPI resource files in `rpc-core`.
- Netty request/response messages already carry `serializeType` and `compressType`.

The main gap is that the runtime still directly depends on concrete classes such as `KryoSerializer`, `GzipCompress`, and `RandomLoadBalance`.

## Change List By File

### 1. SPI infrastructure

#### `rpc-core/src/main/java/com/rip/rpc/spi/CustomLoader.java`

Keep the loader as the base implementation, but make two small improvements during the refactor:

- Add a clearer error when the requested extension name is missing from `clazzCache`.
- Consider exposing a helper like `getOrDefault(name, defaultName)` to simplify callers.

No structural rewrite is required here unless you want a richer feature set later.

#### `rpc-core/src/main/java/com/rip/rpc/spi/Holder.java`

No functional changes expected. It can continue to cache singleton-style instances per extension name.

### 2. Add a thin extension facade

#### New file suggestion: `rpc-core/src/main/java/com/rip/rpc/spi/ExtensionFactory.java`

Add a small helper class to avoid repeating `CustomLoader.getLoader(...).get(...)` everywhere.

Suggested responsibilities:

- `getSerializer(String name)`
- `getCompress(String name)`
- `getLoadBalance(String name)`
- Centralize defaults and invalid-name exceptions

This file is optional, but it will keep Netty codec and registry code much cleaner.

### 3. Register all extension implementations

#### `rpc-core/src/main/resources/META-INF/Socketrpcc/com.rip.rpc.serialize.Serializer`

Already exists. Keep and verify entries:

- `kryo=com.rip.rpc.serialize.impl.KryoSerializer`
- `hessian=com.rip.rpc.serialize.impl.HessianSerializer`
- `protostuff=com.rip.rpc.serialize.impl.ProtostuffSerializer`

If you want a true custom example, add a valid implementation and register it here.

#### `rpc-core/src/main/resources/META-INF/Socketrpcc/com.rip.rpc.loadbalance.LoadBalance`

This file currently does not expose all implementations. Expand it to include:

- `random=com.rip.rpc.loadbalance.impl.RandomLoadBalance`
- `round=com.rip.rpc.loadbalance.impl.RoundLoadBalance`
- `consistentHash=com.rip.rpc.loadbalance.impl.ConsistentHashLoadBalance`

Right now only `ConsistentHash` is registered, so SPI-based load balancing is incomplete.

#### New file suggestion: `rpc-core/src/main/resources/META-INF/Socketrpcc/com.rip.rpc.compress.Compress`

Create this resource file and register:

- `gzip=com.rip.rpc.compress.impl.GzipCompress`

If more compression algorithms are added later, this becomes the extension point.

### 4. Make configuration actually drive runtime choices

#### `rpc-core/src/main/java/com/rip/rpc/config/RpcConfig.java`

Expand the config object to include at least:

- `serializer`
- `compress`
- `loadBalance`

Optional later:

- `transport`
- `cacheType`

Recommended defaults:

- `serializer = kryo`
- `compress = gzip`
- `loadBalance = random`

#### `rpc-core/src/main/java/com/rip/rpc/util/ConfigUtils.java`

This class is currently unfinished and does not really load configuration. Complete it so that it:

- Loads `rpc-config.properties` if present
- Falls back to `RpcConfig` defaults if the file does not exist
- Exposes a public getter such as `getRpcConfig()`

Recommended property keys:

- `serializer=kryo`
- `compress=gzip`
- `loadBalance=random`

### 5. Fix enum mapping between config/protocol and SPI names

#### `rpc-core/src/main/java/com/rip/rpc/enums/SerializeType.java`

This enum needs cleanup before SPI can be trusted:

- `PROTOSTUFF` currently shares the same byte code as `KRYO`
- The enum should have unique byte codes for all types
- The string `desc` values should align with SPI registration names

Recommended mapping:

- `CUSTOM = 0 / custom`
- `KRYO = 1 / kryo`
- `HESSIAN = 2 / hessian`
- `PROTOSTUFF = 3 / protostuff`

#### `rpc-core/src/main/java/com/rip/rpc/enums/CompressType.java`

Keep `gzip` aligned with the SPI registration name. If you add more algorithms later, give each one a unique code and matching descriptor.

### 6. Replace hard-coded serializer and compressor in the Netty codec

#### `rpc-core/src/main/java/com/rip/rpc/transmission/netty/codec/NettyRpcEncoder.java`

Current problem:

- The encoder always uses `KryoSerializer`
- The encoder always uses `GzipCompress`

Required change:

- Resolve `Serializer` from `rpcMsg.getSerializeType()`
- Resolve `Compress` from `rpcMsg.getCompressType()`
- Convert enum metadata to SPI names, then fetch implementations through the custom loader

After this change, the encoder will honor message metadata instead of fixed classes.

#### `rpc-core/src/main/java/com/rip/rpc/transmission/netty/codec/NettyRpcDecoder.java`

Current problem:

- The decoder parses serializer/compressor type from the header
- But it ignores those values and still deserializes with `KryoSerializer` and `GzipCompress`

Required change:

- Use the parsed `serializeType` to choose the proper `Serializer`
- Use the parsed `compressType` to choose the proper `Compress`

This is the most important functional SPI integration point in the project.

### 7. Make the client build messages from config

#### `rpc-core/src/main/java/com/rip/rpc/transmission/netty/client/NettyRpcClient.java`

Current problem:

- Request messages are always marked as `SerializeType.KRYO`
- Request messages are always marked as `CompressType.GZIP`

Required change:

- Read the configured serializer/compress choice from `RpcConfig`
- Convert config values to enum values
- Fill `RpcMsg` headers with the configured types

That allows the client to drive the wire protocol through configuration.

#### `rpc-core/src/main/java/com/rip/rpc/transmission/netty/client/NettyRpcClientHandler.java`

Heartbeat packets also hard-code `KRYO` and `GZIP`.

You can either:

- Keep heartbeat aligned with the main runtime config, or
- Standardize heartbeat on one built-in codec and document that choice

Using the same runtime config is simpler and more consistent.

#### `rpc-core/src/main/java/com/rip/rpc/transmission/netty/server/NettyRpcServerHandler.java`

Response messages also hard-code `KRYO` and `GZIP`.

Recommended change:

- Echo back the request's serializer/compress type in the response header

That is safer than forcing the server default during response encoding.

### 8. Make service discovery use SPI-based load balancing

#### `rpc-core/src/main/java/com/rip/rpc/registry/impl/ZkServiceDiscovery.java`

Current problem:

- The constructor receives a `LoadBalance`
- But it still overwrites it with `RandomLoadBalance`

Required change:

- Stop hard-coding `RandomLoadBalance`
- Resolve `LoadBalance` by configuration name using the SPI loader
- Respect constructor injection if a `LoadBalance` is explicitly passed

This file is the main place where SPI should control load balancing.

### 9. Revisit caching construction if you want it to become pluggable

#### `rpc-core/src/main/java/com/rip/rpc/proxy/RpcClientProxy.java`

Current problem:

- Cache is directly constructed with `new RedisCache()`

This is not blocking SPI for serializer/compress/load-balance, but if you want a cleaner framework design you can later abstract cache selection the same way:

- `Cache` as extension point
- `redis` as default implementation

For the first SPI integration round, this can stay as-is unless you want a broader plugin model.

### 10. Repair the sample extension in test-server

#### `test-server/src/main/java/com/rip/server/MySerializer.java`

This sample currently returns empty values and cannot be used as a real custom serializer.

Required change if you want a working demo:

- Implement `serialize`
- Implement `deserialize`

#### `test-server/src/main/resources/META-INF/Socketrpcc/com.pig.rpc.serialize.Serializer`

Current problem:

- The resource path uses `com.pig` instead of `com.rip`
- The class path inside the file also points to the wrong package

Required change:

- Rename the resource file to `com.rip.rpc.serialize.Serializer`
- Register the real implementation class name

Without this fix, the sample custom extension will never be discovered by your loader.

## Recommended Refactor Order

1. Fix enum code conflicts in `SerializeType`
2. Complete `RpcConfig` and `ConfigUtils`
3. Add or complete SPI registration files
4. Add a small extension facade
5. Refactor `NettyRpcEncoder` and `NettyRpcDecoder`
6. Refactor `NettyRpcClient`, `NettyRpcClientHandler`, and `NettyRpcServerHandler`
7. Refactor `ZkServiceDiscovery`
8. Fix the `test-server` custom serializer demo

## Validation Checklist

After the refactor, verify these scenarios:

- `serializer=kryo` works end-to-end
- `serializer=hessian` works end-to-end
- `serializer=protostuff` works end-to-end
- `compress=gzip` still works
- `loadBalance=random` selects different providers
- `loadBalance=round` rotates providers
- `loadBalance=consistentHash` is stable for the same key
- A bad extension name fails fast with a clear message

## Notes On Scope

This plan only covers turning the current SPI into an actual runtime mechanism. It does not include:

- Replacing the custom SPI with Java `ServiceLoader`
- Refactoring transport selection between `socket` and `netty`
- Making cache, registry, or transport fully pluggable

Those can be done later after the serializer/compress/load-balance path is stable.
