package com.data.system.domain.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 强震_传感器设备返回实体
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 11:00
 **/
public class QiangzhenDeviceVo implements Serializable {

    /** 设备id **/
    private Integer id;

    /** 设备名称 **/
    private String name;

    /** 模型URL **/
    private String url;

    /** mqtt消息topic **/
    private String topic;

    /** 设备位置坐标 **/
    private CGposit cGposit;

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

    public CGposit getcGposit() {
        return cGposit;
    }

    public void setcGposit(CGposit cGposit) {
        this.cGposit = cGposit;
    }

    public static class CGposit implements Serializable {
        private BigDecimal x;
        private BigDecimal y;
        private BigDecimal z;

        public BigDecimal getX() {
            return x;
        }

        public void setX(BigDecimal x) {
            this.x = x;
        }

        public BigDecimal getY() {
            return y;
        }

        public void setY(BigDecimal y) {
            this.y = y;
        }

        public BigDecimal getZ() {
            return z;
        }

        public void setZ(BigDecimal z) {
            this.z = z;
        }
    }

}
