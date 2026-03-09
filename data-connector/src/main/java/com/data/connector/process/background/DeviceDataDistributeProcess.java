package com.data.connector.process.background;

import com.data.common.bean.device.OriginData;
import com.data.connector.ConnectorGlobal;
import com.data.connector.process.business.service.DeviceProcessService;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * TCP接收数据后，放入originDataQueue，此线程用于把数据分发给集中服务distributeCenterService
 *distributeCenterService 将再次分配给不同的服务
 * @author liyudong
 * @version 1.0
 * @description 设备数据分发处理
 * @date 2023/10/16 10:11:46
 */
@Slf4j
public class DeviceDataDistributeProcess implements Runnable{
    private final ThreadPoolExecutor poolExecutor;
    private final DeviceProcessService deviceProcessService;

    public DeviceDataDistributeProcess(ThreadPoolExecutor poolExecutor, DeviceProcessService deviceProcessService) {
        this.poolExecutor = poolExecutor;
        this.deviceProcessService = deviceProcessService;
    }
    @Override
    public void run() {
        log.info("数据分发线程启动");
        while(ConnectorGlobal.globalRunningFlag.get()){
            try{
                OriginData originData = ConnectorGlobal.originDataQueue.take();
                poolExecutor.execute(()->{
                    deviceProcessService.readChannel(originData.getDevice(), originData.getData());
                });
                
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
}
