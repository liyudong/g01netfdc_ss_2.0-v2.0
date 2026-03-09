package com.data.system.domain;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 强震_传感器设备表
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 10:44
 **/
public class QiangzhenDevice implements Serializable {

    /** 主键 **/
    private Integer id;

    /** 设备名称 **/
    private String name;

    /** 设备URL **/
    private String url;

    /** mqtt消息topic **/
    private String topic;

    /** x坐标 **/
    private BigDecimal posit_x;

    /** y坐标 **/
    private BigDecimal posit_y;

    /** z坐标 **/
    private BigDecimal posit_z;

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

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public BigDecimal getPosit_x() {
        return posit_x;
    }

    public void setPosit_x(BigDecimal posit_x) {
        this.posit_x = posit_x;
    }

    public BigDecimal getPosit_y() {
        return posit_y;
    }

    public void setPosit_y(BigDecimal posit_y) {
        this.posit_y = posit_y;
    }

    public BigDecimal getPosit_z() {
        return posit_z;
    }

    public void setPosit_z(BigDecimal posit_z) {
        this.posit_z = posit_z;
    }
}
