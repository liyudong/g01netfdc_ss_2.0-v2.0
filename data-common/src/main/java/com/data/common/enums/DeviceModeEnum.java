package com.data.common.enums;

import lombok.Getter;

/**
 * @author liyudong
 * @version 1.0
 * @description 设备模式
 * @date 2023/10/15 09:19:37
 */
@Getter
public enum DeviceModeEnum {
    SERVER("SERVER", "服务端模式"),
    CLIENT("CLIENT", "客户端模式");
    final String mode;
    final String desc;

    DeviceModeEnum(String mode, String desc) {
        this.mode = mode;
        this.desc = desc;
    }

}
