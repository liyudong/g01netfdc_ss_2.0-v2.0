package com.data.bolt.fan.bean;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机结论统计信息
 * @date 2023/10/24 10:03:27
 */
@Data
public class FanConclusionStatistic implements java.io.Serializable{
    private static final long serialVersionUID = 5624950084188955444L;
    //风机叶片总数
    private long y_total ;
    //风机告警总数
    private long y_warn;

    private long j_total;
    private long j_warn;

    private long f_warn;
    private long f_total;

    private long jt_warn;
    private long jt_total;

}
