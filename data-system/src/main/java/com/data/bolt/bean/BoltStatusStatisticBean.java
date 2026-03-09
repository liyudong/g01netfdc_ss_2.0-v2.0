package com.data.bolt.bean;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 状态统计bean
 * @date 2023/10/27 15:09:05
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BoltStatusStatisticBean implements java.io.Serializable {
    private static final long serialVersionUID = -881316428224064590L;
    /**
     * 总数
     */
    private long totalCount;
    private String name;
    /**
     * 正常数目
     */
    private long greenCount;
    /**
     * 预警
     */
    private long  yellowCount;
    /**
     * 红色
     */
    private long redCount;
    /**
     * 离线
     */
    private long offCount;
    /**
     * 采集仪总数
     */
    private long deviceTotalCount;
    private long boltCount;
    private long boltWarnCount;
}
