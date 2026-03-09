package com.data.common.bean.device.bolt;

import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 前端配置数据对象
 * @date 2023/10/12 10:45:09
 */
@lombok.Data
public class DataConfigBean implements java.io.Serializable{
    /**
     * 采集仪列表
     */
    private List<BoltDeviceInstance> deviceList;
    private String projectCode;

}
