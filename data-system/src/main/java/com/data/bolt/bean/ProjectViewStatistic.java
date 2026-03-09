package com.data.bolt.bean;


import com.data.bolt.fan.bean.FanViewStatistic;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 项目统计信息
 * @date 2023/10/28 15:10:47
 */
@Data
public class ProjectViewStatistic implements  java.io.Serializable{
    private static final long serialVersionUID = 3312849036747622463L;
    /**
     * 叶片
     */
    private  long leafTotalCount = 0;
    private long leafWarnCount = 0;
    /**
     * 机组
     */
    private long unitTotalCount = 0;
    private long unitWarnCount = 0;
    /**
     * 法兰盘
     */
    private long deviceHardwareTotalCount = 0;
    private long deviceHardwareWarnCount = 0;
    /**
     * 基础
     */
    private long baseTotalCount = 0;
    private long baseWarnCount = 0;
    /**
     * 采集仪
     */
    private long  deviceTotalCount = 0;
    private long  deviceWarnCount = 0;
    /**
     * 螺栓
     */
    private long boltTotalCount = 0;
    private long boltWarnCount = 0;
    /**
     * 风机统计信息
     */
    private List<FanViewStatistic> fanStatisticList = new ArrayList<>();

}
