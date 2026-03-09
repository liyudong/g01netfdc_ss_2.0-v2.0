package com.data.common.bean.device.bolt;

import com.data.common.enums.DeviceModeEnum;
import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备
 * @date 2023/10/15 09:18:10
 */
@Data
public class Device implements java.io.Serializable{
    /**
     * 设备编码
     */
    private String deviceCode;
    /**
     * 设备IP
     */
    private String ip;
    /**
     * 端口，设备为服务端模式需要提供
     */
    private int port;
    /**
     * 设备当前模式
     */
    private DeviceModeEnum currentMode;
    /**
     * 设备上一个模式
     */
    private DeviceModeEnum preMode;
    /**
     * 初始化指令
     */
    private byte[] initCmd;
}
