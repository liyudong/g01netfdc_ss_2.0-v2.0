package com.data.common.bean.device;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备模型
 * @date 2023/10/25 08:37:43
 */

public interface DeviceModel {

     public  String getHandle();
     public String getDeviceMode();
     public void closeSelf();
     public void executeInitCommand(Long address);
     public int getInterval();
     public void task();
     public String ip();
     public int port();
     public String mode();
     public String name();
     public int channelCount();

}
