package com.data.common.bean.device.bolt;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 结论对象
 * @date 2023/10/23 13:50:46
 */
@Data
public class ConclusionBean implements java.io.Serializable{
    private static final long serialVersionUID = -1325220197205167690L;
    private String desc = "";
    private String status = "";
    private String objectName = "";

}
