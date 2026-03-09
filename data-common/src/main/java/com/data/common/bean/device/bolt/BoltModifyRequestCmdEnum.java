package com.data.common.bean.device.bolt;

import lombok.Getter;

/**
 * @author liyudong
 * @version 1.0
 * @description 螺栓采集命令枚举
 * @date 2023/10/19 09:14:05
 */
@Getter
public enum BoltModifyRequestCmdEnum {
    MODIFY_ADDRESS("修改模块地址",(byte)0x06,(short)1),
    MODIFY_BAUD("修改波特率",(byte)0x06,(short)2),
    RESET_ZERO("角度置0",(byte)0x06,(short)18);

    /**
     * 命令名称
     */
    String name;


    /**
     * 功能码
     */
    byte type;
    /**
     * 数据地址
     */
    short dataAddress;

    BoltModifyRequestCmdEnum(String name, byte type, short dataAddress){

        this.name = name;
        this.dataAddress = dataAddress;
        this.type = type;
    }



}
