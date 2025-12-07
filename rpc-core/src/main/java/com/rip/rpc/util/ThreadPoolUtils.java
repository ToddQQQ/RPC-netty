package com.rip.rpc.util;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import java.util.*;
import java.util.Map;
import java.util.concurrent.*;
//import java.util.;
@Slf4j

public final class ThreadPoolUtils {

    private static final Map<String,ExecutorService> THREAD_POOL_CACHE = new ConcurrentHashMap<>();
    private static final int CPU_NUM = Runtime.getRuntime().availableProcessors();
    private static final int CPU_INTENSIVE_NUM = CPU_NUM+1;
    private static final int IO_INTENSIVE_NUM = CPU_NUM*2;
    private static final int DEFAULT_KEEP_ALIVE_TIME = 60;
    private static final int DEFAULT_QUEUE_SIZE = 128;

    public static ExecutorService createCpuIntensiveThreadPool(String poolName){
        return createThreadPool(CPU_INTENSIVE_NUM ,poolName);
    }
    public static ExecutorService createIoIntensiveThreadPool(String poolName){
        return createThreadPool(IO_INTENSIVE_NUM,poolName);
    }

    public static ExecutorService createThreadPool(
                                                    int corePoolSize,
                                                    String poolName
                                                    ){
        return createThreadPool(corePoolSize,corePoolSize,poolName);
    }




    public static ExecutorService createThreadPool(int corePoolSize,
                                                   int maximumPoolSize,
                                                   String poolName
                                                    ){
        return createThreadPool(corePoolSize,maximumPoolSize,DEFAULT_KEEP_ALIVE_TIME,DEFAULT_QUEUE_SIZE,poolName);
    }

    public static ExecutorService createThreadPool(
                                                    int corePoolSize,
                                                   int maximumPoolSize,
                                                   long keepAliveSeconds,
                                                   int  queueSize,
                                                   String poolName
                                                    ){
        return createThreadPool(corePoolSize,maximumPoolSize,keepAliveSeconds,queueSize,poolName,false);
    }



    public static ExecutorService createThreadPool(int corePoolSize,
                                                   int maximumPoolSize,
                                                   long keepAliveSeconds,
                                                   int  queueSize,
                                                   String poolName,
                                                   boolean isDaemon
                                                    ){
        if(THREAD_POOL_CACHE.containsKey(poolName)){
            return THREAD_POOL_CACHE.get(poolName);
        }

        ExecutorService executorService= new ThreadPoolExecutor(
            corePoolSize,
            maximumPoolSize,
            keepAliveSeconds,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(queueSize), //线程池的任务队列，ArrayBlockingQueue不会OOM
            createThreadFactory(poolName,isDaemon)
        );
        log.debug("创建线程池：{}",poolName);
        THREAD_POOL_CACHE.put(poolName, executorService);
        return executorService;
    }


    public static ThreadFactory createThreadFactory(String poolName){
        return createThreadFactory(poolName,false);
    }

    public static ThreadFactory createThreadFactory(String poolName,boolean isDaemon){
        ThreadFactoryBuilder threadFactoryBuilder = ThreadFactoryBuilder.create().setDaemon(isDaemon);

        if(StrUtil.isBlank(poolName)){
            return threadFactoryBuilder.build();
        }

        return threadFactoryBuilder
                .setNamePrefix(poolName)
                .build();
    }
    public static void shutDownAll(){
        THREAD_POOL_CACHE.entrySet().parallelStream().
                forEach((Map.Entry<String,ExecutorService> entry)->{
                    String poolName= entry.getKey();
                    ExecutorService executorService=entry.getValue();


                    executorService.shutdown();

                    log.info("{}，线程池开始停止。。。",poolName);

                    try {
                        if(executorService.awaitTermination(10, TimeUnit.SECONDS)){
                            //等待终止
                            log.info("{},线程池已停止",poolName);
                        }else{
                            log.info("{},线程池10秒内未停止，强制停止",poolName);
                            executorService.shutdownNow();
                        }
                    } catch (InterruptedException e) {
                        log.error("{},线程池停止异常",poolName);
                        executorService.shutdownNow();
                    }
                });
    }
}
