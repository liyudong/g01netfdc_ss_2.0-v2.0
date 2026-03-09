package com.data;

import com.data.bolt.master.domain.BoltChanelInitRecord;
import com.data.common.bean.device.bolt.ChannelConfigBean;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author liyudong
 * @version 1.0
 * @description 全局变量类
 * @date 2023/10/17 14:09:17
 */
public class DataDbGlobal {
    /**
     * 表名是否存在
     */
    public static Map<String, Boolean> tableExitMap = new HashMap<>();
    /**
     * 风机信息
     */







    /**
     * 缓存每个采集仪下的螺栓每个地址的最近五个采集值
     */

    public static ConcurrentHashMap<String, Map<Long, ChannelConfigBean>> boltChannelMap = new ConcurrentHashMap<>();

    /**
     * 通道圈数记录
     */
    public static ConcurrentHashMap<String,Map<Long, BoltChanelInitRecord>> channelInitRecordMap  = new ConcurrentHashMap<>();
    /**
     * 数据入库缓存
     */
    public static  BlockingQueue<Object> dataQueue = new LinkedBlockingQueue<>(5000);
    /**
     * 线程执行标志
     */

    public static AtomicBoolean runAbleFlag = new AtomicBoolean(true);

}
