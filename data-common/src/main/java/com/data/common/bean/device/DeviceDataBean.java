package com.data.common.bean.device;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 采集仪数据对象
 * @date 2023/10/12 14:18:34
 */
@Data
public class DeviceDataBean implements java.io.Serializable{
    private static final long serialVersionUID = -4790799757197933505L;
    /**
     * 采集仪IP
     */
    private String ip;
    /**
     * 采集开始时间
     */
    private long gatherStartTime;
    /**
     * 采集完成时间
     */
    private long gatherEndTime;
    /**
     * 实际对象
     */
    private DeviceModel targetObj;

    /**
     * 入库mq队列时间
     */
    private long enterMqQueTime;
    /**
     * 出mq队列时间
     */
    private long outMqQueTime;
    /**
     * 设备编码
     */
    private String deviceCode;
    /**
     * 记录入库开始前时间
     */

    private long enterDbBeforeTime;
    /**
     * 记录完成入库后的时间
     */
    private long dbFinishedTime;

}
