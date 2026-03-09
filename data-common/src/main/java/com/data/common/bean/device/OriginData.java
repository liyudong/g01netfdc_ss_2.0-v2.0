package com.data.common.bean.device;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 原始数据
 * @date 2023/10/16 10:05:31
 */
@Data
public class OriginData implements java.io.Serializable{

    private static final long serialVersionUID = 7313627271369864934L;
    private byte[] data;

    private DeviceModel device;
    /**
     * 通道ID
     */
    private String channelId;

}
