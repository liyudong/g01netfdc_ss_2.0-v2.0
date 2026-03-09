package com.data.bolt.vibration.bean;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 结构震动通道配置文件
 * @date 2023/10/27 13:45:37
 */
@Data
public class StructuralChannelConfigBean {
    private String address;
    private String channelName;
    private int channelNo;

}
