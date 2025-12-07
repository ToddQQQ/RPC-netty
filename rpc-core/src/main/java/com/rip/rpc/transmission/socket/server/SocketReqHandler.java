package com.rip.rpc.transmission.socket.server;

import com.rip.rpc.dto.RpcReq;
import com.rip.rpc.dto.RpcResp;
import com.rip.rpc.handler.RpcReqHandler;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
@Slf4j
@AllArgsConstructor
public class SocketReqHandler  implements Runnable{
    private final Socket socket;
    private final RpcReqHandler rpcReqHandler;
    @SneakyThrows
    @Override
    public void run() {
        ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());

        RpcReq rpcReq = (RpcReq) inputStream.readObject();
        System.out.println(rpcReq);
        //假如调用了rpcReq的接口实现类方法
        //String data ="12312312";

        Object data = rpcReqHandler.invoke(rpcReq);

        ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
        RpcResp <?> rpcResp=RpcResp.success(rpcReq.getReqId(), data);
        outputStream.writeObject(rpcResp);
        outputStream.flush();
    }
}
