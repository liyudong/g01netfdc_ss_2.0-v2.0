package com.data.bolt.vibration.bean;

import lombok.Data;

import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 结构震动采集仪
 * @date 2023/10/27 13:47:08
 */
@Data
public class StructureDeviceConfigBean {
    private  String deviceName;
    /**
     * 通道列表
     */
    private List<StructuralChannelConfigBean> channelConfigBeanList;
    /**
     * IP地址
     */
    private String ip;
    /**
     * 端口
     */
    private long port;

}
