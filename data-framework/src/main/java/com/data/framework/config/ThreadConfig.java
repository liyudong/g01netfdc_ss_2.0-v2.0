package com.data.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author liyudong
 * @version 1.0
 * @description 线程配置类
 * @date 2023/10/13 13:38:42
 */
@Configuration
public class ThreadConfig {
    private final AtomicInteger threadNumber = new AtomicInteger(1);
    @Bean("DataThreadPool")
   public ThreadPoolExecutor threadPoolExecutor(){
        RejectedExecutionHandler handler = new ThreadPoolExecutor.DiscardOldestPolicy();
        return new ThreadPoolExecutor(
                5, // 核心线程数
                10, // 最大线程数
                60, // 线程空闲时间
                TimeUnit.SECONDS, // 时间单位
                new ArrayBlockingQueue<>(10000), // 任务队列
                new CustomThreadFactory(), // 线程工厂
               handler  // 拒绝策略
        );
   }
    @Bean("originDataThread")
    public ThreadPoolExecutor originDataThreadPoolExecutor(){
        RejectedExecutionHandler handler = new ThreadPoolExecutor.DiscardOldestPolicy();
        return new ThreadPoolExecutor(
                10, // 核心线程数
                10, // 最大线程数
                60, // 线程空闲时间
                TimeUnit.SECONDS, // 时间单位
                new ArrayBlockingQueue<>(10000), // 任务队列
                new CustomThreadFactory(), // 线程工厂
                handler  // 拒绝策略
        );
    }
    @Bean("activeConnectSingleThreadPoolExecutor")
    public ThreadPoolExecutor activeConnectSingleThreadPoolExecutor(){
        RejectedExecutionHandler handler = new ThreadPoolExecutor.DiscardOldestPolicy();
        return new ThreadPoolExecutor(
                1, // 核心线程数
                1, // 最大线程数
                60, // 线程空闲时间
                TimeUnit.SECONDS, // 时间单位
                new ArrayBlockingQueue<>(10000), // 任务队列
                new CustomThreadFactory(), // 线程工厂
                handler  // 拒绝策略
        );
    }
    @Bean("dbInsertThreadPoolExecutor")
    public ThreadPoolExecutor dbInsertThreadPoolExecutor(){
        RejectedExecutionHandler handler = new ThreadPoolExecutor.DiscardOldestPolicy();
        return new ThreadPoolExecutor(
                5, // 核心线程数
                5, // 最大线程数
                60, // 线程空闲时间
                TimeUnit.SECONDS, // 时间单位
                new ArrayBlockingQueue<>(10000), // 任务队列
                new CustomThreadFactory(), // 线程工厂
                handler  // 拒绝策略
        );
    }
   class CustomThreadFactory implements ThreadFactory {
       @Override
       public Thread newThread(Runnable r) {
           // 可以设置线程为守护线程、优先级等
           return new Thread(r, "数据队列处理线程-" + threadNumber.getAndIncrement());
       }
   }

}
