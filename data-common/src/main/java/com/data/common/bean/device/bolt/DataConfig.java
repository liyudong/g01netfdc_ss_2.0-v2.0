package com.data.common.bean.device.bolt;

import lombok.Data;

import java.util.List;

/**
 *  采集仪列表对象
 *
 * @author liyudong
 */
@Data
public class DataConfig implements java.io.Serializable{
    private List<DeviceConfig> deviceList;



}
