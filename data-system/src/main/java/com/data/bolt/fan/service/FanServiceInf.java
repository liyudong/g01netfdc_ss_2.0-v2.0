package com.data.bolt.fan.service;

import com.data.bolt.bean.BoltStatusStatisticBean;
import com.data.bolt.bean.FanExtraData;
import com.data.bolt.device.bean.ChannelStatusBean;
import com.data.common.bean.device.bolt.ChannelConfigBean;


import java.util.List;
import java.util.Map;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机接口
 * @date 2023/10/23 14:03:30
 */
public interface FanServiceInf {

    /**
     * 所有项目风机统计信息
     * @return
     */
    public    Map<String, Map<String, FanExtraData>> getFanExtraData();
    public Map<String,Map<String, BoltStatusStatisticBean>> statisticByDefaultProject();
    public BoltStatusStatisticBean statisticData(List<ChannelStatusBean> resultList);

    public List<ChannelStatusBean> getChannelStatus(String tableName, List<ChannelConfigBean> channelList);
}
