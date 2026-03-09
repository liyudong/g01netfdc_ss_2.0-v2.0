package com.data.bolt.vibration.bean;

import lombok.Data;

import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机
 * @date 2023/10/27 13:48:53
 */
@Data
public class StructuralFanConfigBean {
    /**
     * 风机名称
     */
    private String fanName;
    /**
     * 采集仪列表
     */
    private List<StructureDeviceConfigBean> deviceConfigBeanList;
}
