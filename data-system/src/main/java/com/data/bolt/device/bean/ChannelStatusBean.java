package com.data.bolt.device.bean;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 通道状态
 * @date 2023/10/19 14:56:12
 */
@Data
public class ChannelStatusBean implements  java.io.Serializable{
    private static final long serialVersionUID = 2892375277925251118L;
    /**
     * 名称
     */
    private String name;
    /**
     * 地址
     */
    private String id;
    /**
     * 背景
     */
    private String Bcolor;

    private String Rcolor;
    private String Rnum;


}
