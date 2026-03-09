package com.data.system.domain;

import java.io.Serializable;

/**
 * 强震_传感器设备模型表
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 10:50
 **/
public class QiangzhenDeviceModel implements Serializable {

    /** 主键 **/
    private Integer id;

    /** 模型名称 **/
    private String name;

    /** 模型URL **/
    private String url;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
