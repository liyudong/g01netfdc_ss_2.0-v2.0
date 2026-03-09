package com.data.connector.process.background;

import com.data.activemq.MqSenderService;
import com.data.common.bean.device.DeviceDataBean;
import com.data.connector.ConnectorGlobal;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备数据发送到mq队列中，路径1.通道实例组装数据.2.放入dataQueue 3.此线程发送到mq 4.入库模块监听mq
 * @date 2023/10/13 15:37:22
 */
@Slf4j
public class DeviceUnionDataSendProcess implements Runnable {

    private final MqSenderService mqSenderService;

    public DeviceUnionDataSendProcess( MqSenderService mqSenderService) {

        this.mqSenderService = mqSenderService;
    }

    @Override
    public void run() {
        log.info("开启数据处理线程");
        while (ConnectorGlobal.globalRunningFlag.get()) {
            try {

                DeviceDataBean data = ConnectorGlobal.dataQueue.take();
                //记录入mq时间
                data.setEnterMqQueTime(System.currentTimeMillis());
                mqSenderService.send(data);

            } catch (Exception e) {
                e.printStackTrace();
                log.error("发生异常:{}", e.getMessage());
            }


        }

    }
}
