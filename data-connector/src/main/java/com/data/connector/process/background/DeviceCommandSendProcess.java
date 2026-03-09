package com.data.connector.process.background;

import com.data.common.bean.device.bolt.DelayRequest;
import com.data.common.bean.device.bolt.DeviceQueryCmd;
import com.data.common.enums.DeviceProductTypeEnum;
import com.data.common.utils.spring.SpringUtils;
import com.data.connector.ConnectorGlobal;
import com.data.connector.process.business.service.DeviceProcessService;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liyudong
 * @version 1.0
 * @description 向设备发送命令线程
 *
 * @date 2023/10/15 14:08:09
 */
@Slf4j
public class DeviceCommandSendProcess implements Runnable{
    @Override
    public void run() {
        log.info("请求设备命令发送线程启动");
        while (ConnectorGlobal.globalRunningFlag.get()) {
            try {
                DelayRequest<DeviceQueryCmd> delay = ConnectorGlobal.delayQueue.take();

                DeviceQueryCmd source = delay.getSourceObj();

                DeviceProcessService service = SpringUtils.getBean(source.getHandle());
                service.sendChannelQueryCmd(source.getDevice(),source.getAddress(),source.getCmd());

            } catch (Exception e) {
                e.printStackTrace();
                log.error("发生异常:{}", e.getMessage());
            }


        }
    }
}
