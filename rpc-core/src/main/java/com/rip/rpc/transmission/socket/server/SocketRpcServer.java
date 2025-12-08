package com.rip.rpc.transmission.socket.server;

import com.rip.rpc.config.RpcServiceConfig;
import com.rip.rpc.constant.RpcConstant;
import com.rip.rpc.factory.SingletonFactory;
import com.rip.rpc.handler.RpcReqHandler;
import com.rip.rpc.provider.ServiceProvider;
import com.rip.rpc.provider.impl.ZkServiceProvider;
import com.rip.rpc.transmission.RpcServer;
import com.rip.rpc.util.ShutdownHookUtils;
import com.rip.rpc.util.ThreadPoolUtils;
import lombok.extern.slf4j.Slf4j;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;

@Slf4j
public class SocketRpcServer implements RpcServer {
    private final int port;
    private final ServiceProvider serviceProvider;
    private final RpcReqHandler rpcReqHandler;
    private final ExecutorService executor;

    public SocketRpcServer(){
        this(RpcConstant.SEVER_PORT);
    }
    public SocketRpcServer(int port) {
        this(port, SingletonFactory.getInstance(ZkServiceProvider.class));
    }

    public SocketRpcServer(int port, ServiceProvider serviceProvider) {
        this.port = port;
        this.serviceProvider = serviceProvider;
        this.rpcReqHandler = new RpcReqHandler(serviceProvider);
        this.executor= ThreadPoolUtils.createIoIntensiveThreadPool("socket-rpc-server-");
    }

    @Override
    public void start() {
        ShutdownHookUtils.clearAll();
        try(ServerSocket serverSocket = new ServerSocket(port)) {
            //try (...) {} 这种写法会在 try 结束时自动调用 serverSocket.close()，防止资源泄露。
            log.info("service start,port:{}", port);
            Socket socket;
            while((socket=serverSocket.accept())!=null){
                //serverSocket.accept() 是一个阻塞方法：
                //没有客户端连上来时，这里会一直卡住等。
                //一旦有客户端发起 new Socket("127.0.0.1", 8888)，accept() 就会返回一个和客户端对应的 Socket。
                executor.submit(new SocketReqHandler(socket,rpcReqHandler));
            }
        }catch(Exception e) {
            log.error("服务端异常",e);
        }

    }

    @Override
    public void publishService(RpcServiceConfig config) {
        serviceProvider.publishService(config);
    }
//    @SneakyThrows
//    private Object invoke(RpcReq rpcReq){
//        String  rpcServiceName = rpcReq.rpcServiceName();
//        Object service = serviceProvider.getService(rpcServiceName);
//        log.debug("获取到对应服务：{}",service.getClass().getCanonicalName());
//        Method method = service.getClass().getMethod(rpcReq.getMethodName(), rpcReq.getParamTypes());
//        return method.invoke(service,rpcReq.getParams());
//    }
}
