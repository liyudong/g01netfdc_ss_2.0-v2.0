package com.data.bolt.fan.bean;


import com.data.bolt.bean.BoltStatusStatisticBean;
import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机统计对象
 * @date 2023/10/28 15:18:08
 */
@Data
public class FanViewStatistic implements java.io.Serializable{
    private static final long serialVersionUID = -5968031965980223140L;
    private String name;
    private String type = "常规风机";
    private String icon = "";
    private String status = "";
    private FanPartDesc leaf;
    private FanPartDesc unit;
    private FanPartDesc deviceHardware;
    private FanPartDesc base;
//    private FanPartDesc device;
//    private FanPartDesc bolt;
    private BoltStatusStatisticBean statisticBean;
}
