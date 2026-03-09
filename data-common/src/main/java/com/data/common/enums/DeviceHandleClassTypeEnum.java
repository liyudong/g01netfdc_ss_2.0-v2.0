package com.data.common.enums;

import lombok.Getter;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备处理类枚举
 * @date 2023/10/16 09:05:51
 */
@Getter

public enum DeviceHandleClassTypeEnum {
    /**
     * 螺栓
     */
    BOLT_HANDLE("BOLT_HANDLE","螺栓设备"),
    G01NET5_HANDLE("G01NET5_HANDLE","强震仪设备");
    String name;
    String desc;
    DeviceHandleClassTypeEnum( String name, String desc){
        this.name = name;
        this.desc = desc;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
