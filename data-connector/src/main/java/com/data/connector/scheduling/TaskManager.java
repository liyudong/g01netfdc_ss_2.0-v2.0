package com.data.connector.scheduling;

import com.data.common.bean.device.DeviceModel;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.connector.ConnectorGlobal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author liyudong
 * @version 1.0
 * @description 任务管理器
 * @date 2023/10/31 21:03:07
 */
@Component
@Slf4j
public class TaskManager {
    /**
     * 缓存各个采集仪定时任务
     */
    private final Map<String, ScheduledExecutorService> taskMap = new ConcurrentHashMap<>();



    /**
     * 关闭原采集仪定时任务
     * @param instance
     */
    public void stop(DeviceModel instance) {

        ScheduledExecutorService oldTask =    taskMap.get((( BoltDeviceInstance)instance).getDeviceCode());
        if(oldTask!=null){
            oldTask.shutdownNow();
            log.info("关闭上一个设备任务");

            taskMap.remove((( BoltDeviceInstance)instance).getDeviceCode());
        }

    }

    /**
     * 增加采集仪定时任务1
     * @param instance
     */
    public void add(DeviceModel instance) {
        try{
            ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
            executor.scheduleAtFixedRate((( BoltDeviceInstance)instance)::task, 0, (( BoltDeviceInstance)instance).getInterval(), TimeUnit.SECONDS);
            taskMap.put((( BoltDeviceInstance)instance).getDeviceCode(), executor);
            log.info("开启上一个设备任务");
        }catch (Exception e){
            e.printStackTrace();
        }

    }

   public void closeAll(){
       taskMap.forEach((k,v)->{
           v.shutdownNow();

       });
       taskMap.clear();
   }
}
