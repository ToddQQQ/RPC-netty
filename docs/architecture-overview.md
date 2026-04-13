# Socketrpcc Architecture Overview

## Project Positioning

This project is a custom RPC framework with:

- Dynamic proxy based client invocation
- ZooKeeper based service registration and discovery
- Netty based transport as the main current path
- Custom binary message protocol
- Annotation-based resilience features such as retry, circuit breaker, rate limiting, and cache

There is also an older socket transport implementation in the project, but the Netty path is the main evolution line now.

## Module Layout

### `rpc-core`

Framework core implementation:

- RPC request and response model
- Proxy layer
- Registry and provider abstractions
- Netty and socket transports
- Codec
- SPI loader
- Serialization, compression, and load balancing implementations
- Retry, breaker, cache, and limit logic

### `test-api`

Shared API module for demo interfaces and DTOs:

- `User`
- `UserService`

This module plays the role of the contract shared between consumer and provider.

### `test-client`

Demo consumer application:

- Builds a `UserService` proxy
- Issues RPC calls through the framework

### `test-server`

Demo provider application:

- Publishes `UserServiceImpl`
- Starts the server side transport
- Contains a draft custom serializer example

## Core Layering

```mermaid
flowchart LR
    A["Business Call"] --> B["Dynamic Proxy"]
    B --> C["RpcReq Build + Annotations"]
    C --> D["Service Discovery"]
    D --> E["Netty Client"]
    E --> F["Encoder / Protocol"]
    F --> G["Network"]
    G --> H["Netty Server"]
    H --> I["Decoder / Protocol"]
    I --> J["RpcReqHandler"]
    J --> K["Local Service"]
    K --> L["RpcResp"]
    L --> M["Server Encoder"]
    M --> N["Client Decoder"]
    N --> O["Future Complete"]
    O --> P["Proxy Returns Result"]
```

## Main Runtime Components

### 1. Client Proxy Layer

Entry point:

- `rpc-core/src/main/java/com/rip/rpc/proxy/RpcClientProxy.java`

Responsibilities:

- Intercept interface calls through JDK dynamic proxy
- Build `RpcReq`
- Apply client-side annotations such as:
  - `@Cacheable`
  - `@Breaker`
  - `@Retry`
- Delegate network send to `RpcClient`
- Validate response and return the business result

This is the main orchestration point on the consumer side.

### 2. Registry and Discovery Layer

Main files:

- `rpc-core/src/main/java/com/rip/rpc/provider/impl/ZkServiceProvider.java`
- `rpc-core/src/main/java/com/rip/rpc/registry/impl/ZkServiceRegistry.java`
- `rpc-core/src/main/java/com/rip/rpc/registry/impl/ZkServiceDiscovery.java`
- `rpc-core/src/main/java/com/rip/rpc/registry/zk/ZkClient.java`

Responsibilities:

- Provider publishes service names to ZooKeeper
- Consumer looks up service instances from ZooKeeper
- Load balancer selects one target instance from the discovered list

### 3. Transport Layer

Current main path:

- `rpc-core/src/main/java/com/rip/rpc/transmission/netty/client/NettyRpcClient.java`
- `rpc-core/src/main/java/com/rip/rpc/transmission/netty/server/NettyRpcServer.java`

Legacy path still present:

- `rpc-core/src/main/java/com/rip/rpc/transmission/socket/client/SocketRpcClient.java`
- `rpc-core/src/main/java/com/rip/rpc/transmission/socket/server/SocketRpcServer.java`

Netty responsibilities:

- Establish connections
- Maintain channels
- Send asynchronous requests
- Process heartbeat
- Receive responses through `CompletableFuture`

### 4. Protocol and Codec Layer

Main files:

- `rpc-core/src/main/java/com/rip/rpc/dto/RpcReq.java`
- `rpc-core/src/main/java/com/rip/rpc/dto/RpcResp.java`
- `rpc-core/src/main/java/com/rip/rpc/dto/RpcMsg.java`
- `rpc-core/src/main/java/com/rip/rpc/transmission/netty/codec/NettyRpcEncoder.java`
- `rpc-core/src/main/java/com/rip/rpc/transmission/netty/codec/NettyRpcDecoder.java`

Responsibilities:

- Wrap business payload into protocol messages
- Write message header fields such as version, serializer, compressor, and message type
- Serialize and compress payload
- Decode and deserialize on the receiving side

### 5. Provider Invocation Layer

Main files:

- `rpc-core/src/main/java/com/rip/rpc/transmission/netty/server/NettyRpcServerHandler.java`
- `rpc-core/src/main/java/com/rip/rpc/handler/RpcReqHandler.java`

Responsibilities:

- Receive decoded `RpcReq`
- Locate the published service implementation
- Find the target method with reflection
- Apply server-side `@Limit`
- Invoke the local service method
- Wrap the result into `RpcResp`

### 6. Extension and Strategy Layer

Main files:

- `rpc-core/src/main/java/com/rip/rpc/spi/CustomLoader.java`
- `rpc-core/src/main/java/com/rip/rpc/serialize/Serializer.java`
- `rpc-core/src/main/java/com/rip/rpc/compress/Compress.java`
- `rpc-core/src/main/java/com/rip/rpc/loadbalance/LoadBalance.java`

Implemented strategies currently include:

- Serializers: Kryo, Hessian, Protostuff
- Compressor: Gzip
- Load balancers: Random, Round, ConsistentHash

Important note:

The SPI mechanism exists, but it is not yet fully connected to the runtime path. Several core files still instantiate concrete implementations directly.

### 7. Resilience and Cross-Cutting Features

Client side:

- `@Retry` handled in `RpcClientProxy`
- `@Breaker` handled in `RpcClientProxy`
- `@Cacheable` handled in `RpcClientProxy`

Server side:

- `@Limit` handled in `RpcReqHandler`

Supporting files:

- `rpc-core/src/main/java/com/rip/rpc/breaker/CircuitBreaker.java`
- `rpc-core/src/main/java/com/rip/rpc/breaker/CircuitBreakerManager.java`
- `rpc-core/src/main/java/com/rip/rpc/cache/RedisCache.java`

## End-To-End Call Flow

```mermaid
sequenceDiagram
    participant App as Client App
    participant Proxy as RpcClientProxy
    participant Discover as ZkServiceDiscovery
    participant Client as NettyRpcClient
    participant CodecC as Netty Encoder
    participant Server as NettyRpcServerHandler
    participant Handler as RpcReqHandler
    participant Service as UserServiceImpl
    participant CodecS as Netty Decoder

    App->>Proxy: userService.getUser(id)
    Proxy->>Proxy: build RpcReq
    Proxy->>Proxy: cache / breaker / retry logic
    Proxy->>Discover: lookupService(rpcReq)
    Discover-->>Proxy: provider address
    Proxy->>Client: sendReq(rpcReq)
    Client->>CodecC: encode RpcMsg
    CodecC-->>Server: bytes over Netty
    Server->>CodecS: decode RpcMsg
    Server->>Handler: handleRpcReq(rpcReq)
    Handler->>Handler: resolve service + method
    Handler->>Handler: apply @Limit if present
    Handler->>Service: invoke method
    Service-->>Handler: return result / throw error
    Handler-->>Server: RpcResp
    Server-->>Client: RpcResp bytes
    Client-->>Proxy: complete Future
    Proxy->>Proxy: validate response and update breaker/cache
    Proxy-->>App: return result
```

## Request Lifecycle In Words

1. The client obtains an interface proxy through `RpcClientProxy`.
2. A normal Java method call is intercepted and converted into an `RpcReq`.
3. Client-side annotations are processed before the request is sent.
4. Service discovery queries ZooKeeper for available provider addresses.
5. Load balancing selects one provider instance.
6. `NettyRpcClient` packages the request into `RpcMsg`.
7. Encoder serializes and compresses the payload and writes the binary protocol.
8. The server receives the message and decodes it.
9. `RpcReqHandler` looks up the published service and invokes the target method with reflection.
10. The result is wrapped into `RpcResp` and returned over Netty.
11. The client receives the response, completes the waiting future, and the proxy returns the business value.

## Current Design Strengths

- Clear consumer/provider separation
- Good evolution path from simple socket transport to Netty
- Annotation-based resilience features are already integrated into the invocation flow
- Registry, transport, codec, and invocation logic are reasonably separated
- SPI foundation already exists, so the framework is close to becoming configurable and pluggable

## Current Design Gaps

- SPI is only partially wired into runtime
- Configuration loading is incomplete
- Some runtime choices are hard-coded
- `SerializeType` currently has a code conflict
- The sample custom serializer in `test-server` is not usable yet
- Some source files contain garbled comments or log strings due to encoding history

## JDK And Build Guidance

### Current environment observed

- Project source target in `pom.xml`: Java 8
- Local runtime used during verification: JDK 22
- Maven build failure: Lombok and high-version `javac` compatibility issue

### Practical recommendation

For this project, the safest short-term approach is:

1. Build and run with JDK 8 or JDK 17
2. Keep the framework changes separate from environment upgrades
3. After SPI integration is stable, decide whether to modernize the whole build

### Why this is the better order

- The framework itself appears to be written with Java 8 assumptions
- JDK 22 introduces avoidable toolchain noise for an older project
- Mixing framework refactor and build modernization makes debugging harder

### Suggested environment strategy

- If you want to focus on getting the framework usable: switch to JDK 8 or 17 first
- If you want long-term modernization: first stabilize functionality, then upgrade Lombok and plugin versions and retest under JDK 17 or 21

## Suggested Next Steps

1. Follow `docs/spi-integration-plan.md` to wire SPI into serializer, compressor, and load balancer selection
2. Fix configuration loading so runtime choices come from `rpc-config.properties`
3. Clean up enum code conflicts and the broken custom serializer sample
4. Run the project under JDK 8 or 17 and re-verify end-to-end calls
