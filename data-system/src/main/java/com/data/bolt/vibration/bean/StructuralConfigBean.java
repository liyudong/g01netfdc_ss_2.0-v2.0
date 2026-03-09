package com.data.bolt.vibration.bean;

import lombok.Data;

import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 强震配置 读取 结构震动监测数据接收参数
 * @date 2023/10/27 13:43:28
 */
@Data
public class StructuralConfigBean {
    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 风机列表
     */
    private List<StructuralFanConfigBean> fanList;

}
