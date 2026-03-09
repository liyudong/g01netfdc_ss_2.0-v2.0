package com.data.common.bean.device.bolt;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 产品类型
 * @date 2023/10/12 09:15:24
 */
@Data
public class ProductTypeBean implements java.io.Serializable{

    /**
     * 编码
     */
    private int code;
    /**
     * 描述
     */
        private String description;
    /**
     * 单位
     */
    private String unitAll;
    private String codeRead;
}
