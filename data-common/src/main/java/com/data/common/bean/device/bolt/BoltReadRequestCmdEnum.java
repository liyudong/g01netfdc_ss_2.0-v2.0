package com.data.common.bean.device.bolt;

import lombok.Getter;

/**
 * @author liyudong
 * @version 1.0
 * @description 螺栓读取命令枚举
 * @date 2023/10/19 09:29:03
 */
@Getter
public enum BoltReadRequestCmdEnum {
    READ_ADDRESS("读取地址",(byte)0x03,(short)1,(short)1),

    READ_BAUD("读取角度",(byte)0x03,(short)2,(short)1),

    READ_ZERO_ANGLE("读取置零角度",(byte)0x03,(short)18,(short)1),

    READ_CIRCLE_ANGLE("读取单圆角度",(byte)0x03,(short)19,(short)1),

    READ_ROUND("读圈数",(byte)0x03,(short)0x1E,(short)1),

    READ_TEMPERATURE("读取温度",(byte)0x03,(short)0x1B,(short)1),
    READ_VER("读取版本",(byte)0x03,(short)0x20,(short)1);


    String name;
    /**
     * 功能码
     */
    byte type;
    /**
     * 地址
     */
    short address;
    /**
     * 寄存器个数
     */
    short num;
    BoltReadRequestCmdEnum(String name, byte type, short address, short num){
        this.type = type;
        this.address = address;
        this.num = num;
        this.name = name;
    }

}
