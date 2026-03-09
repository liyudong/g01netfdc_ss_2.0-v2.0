package com.data.common.bean.device.bolt;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机对象
 * @date 2023/10/19 16:34:13
 */
@Data
public class FanBean implements java.io.Serializable{
    private static final long serialVersionUID = 4712384053511654333L;
    private long id;
    private String fanName;
    private boolean delFlag;
}
