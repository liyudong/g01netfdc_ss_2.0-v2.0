package com.data.bolt.bean;

import com.data.common.bean.device.bolt.ConclusionBean;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机额外数据
 * @date 2023/10/23 13:53:26
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FanExtraData implements java.io.Serializable{
    private static final long serialVersionUID = -7535300440696167668L;
    /**
     * 采集仪结论
     */
    private ConclusionBean deviceConclusion;
    /**
     * 机组
     */
    private ConclusionBean unitConclusion;
    /**
     * 基础
     */
    private ConclusionBean baseConclusion;

    /**
     * 叶片
     */
    private ConclusionBean leafConclusion;
    /**
     * 采集仪统计信息
     */
    private BoltStatusStatisticBean device;
    /**
     * 螺栓统计信息
     */
    private BoltStatusStatisticBean bolt;
    /**
     * 风机名称
     */

    private String fanName;

}
