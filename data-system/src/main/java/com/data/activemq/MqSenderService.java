package com.data.activemq;

import com.data.common.bean.device.DeviceDataBean;

/**
 * @author liyudong
 * @version 1.0
 * @description 消息发送接口
 * @date 2023/10/13 11:06:11
 */
public interface MqSenderService {
     /**
      * mq发送接口
      * @param msg
      * @return
      */
        boolean send(DeviceDataBean msg);
}
