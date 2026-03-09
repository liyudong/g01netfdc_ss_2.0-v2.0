package com.data.common.enums;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备产品类型
 * @date 2023/10/15 14:12:40
 */
public enum DeviceProductTypeEnum {
    BOLT(1001, "螺栓");

    final int code;
    final String desc;

    DeviceProductTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
   public static DeviceProductTypeEnum getType(int code){
        switch (code){
            case 1001:
                return BOLT;
            default:
                return null;
        }
   }

}
