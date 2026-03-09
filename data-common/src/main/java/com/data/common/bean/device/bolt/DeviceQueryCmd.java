package com.data.common.bean.device.bolt;

import com.data.common.bean.device.DeviceModel;
import com.data.common.enums.DeviceProductTypeEnum;
import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备查询指令
 * @date 2023/10/15 11:40:47
 */
@Data
public class DeviceQueryCmd implements java.io.Serializable{
    /**
     * deviceIP
     */
    private String ip;
    /**
     * 查询命令
     */
    private String cmd;
    /**
     * 产品类型
     */
    private DeviceProductTypeEnum type;
    private int address;
    /**
     * 发送时间
     */
    private long sendTime;
    private String handle;
    /**
     * 附加设备实例
     */
    private DeviceModel device;
}
