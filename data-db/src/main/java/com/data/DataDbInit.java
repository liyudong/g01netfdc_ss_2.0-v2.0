package com.data;

import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.master.domain.BoltChanelInitRecord;
import com.data.bolt.master.service.IBoltInitRecordService;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.thread.DbInsertThread;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author liyudong
 * @version 1.0
 * @description 数据采集模块初始化数据
 * @date 2023/10/19 18:16:06
 */
@Component
@Slf4j
public class DataDbInit {

    @Autowired
    private ProjectConfigInf projectConfigService;
    @Autowired
    private IBoltInitRecordService recordService;
    @Resource(name = "dbInsertThreadPoolExecutor")
    private ThreadPoolExecutor dbThreadPool;

    @PostConstruct
    public void init() {

        //初始化通道的缓存值
        initChannelCacheMap();
        //初始换各个通道的初始值及圈数
        initChannelRound();
        //入库线程
        startDbThread();

    }

    private void initChannelCacheMap() {
        try {
            DataConfigBean config = projectConfigService.getConfigBean();
            List<BoltDeviceInstance> list = config.getDeviceList();
            list.forEach(a -> {
                List<ChannelConfigBean> channelList = a.getChannelList();
                Map<Long, ChannelConfigBean> map = new HashMap<>();
                channelList.forEach(ch -> {
                    map.put((long) ch.getAddress(), ch);
                });
                DataDbGlobal.boltChannelMap.put(a.getDeviceCode(), map);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 初始化各通道的初始值及圈数
     */
    private void initChannelRound() {
        try {
            //获取所有的初始值
            List<BoltChanelInitRecord> list = recordService.selectBoltInitRecordList(new BoltChanelInitRecord());
            for (BoltChanelInitRecord boltInitRecord : list) {
                if (DataDbGlobal.channelInitRecordMap.get(boltInitRecord.getDeviceCode()) == null) {
                    Map<Long, BoltChanelInitRecord> initRecordMap = new HashMap<>();
                    initRecordMap.put(boltInitRecord.getChannelAddress(), boltInitRecord);
                    DataDbGlobal.channelInitRecordMap.put(boltInitRecord.getDeviceCode(), initRecordMap);
                } else {
                    Map<Long, BoltChanelInitRecord> initRecordMap = DataDbGlobal.channelInitRecordMap.get(boltInitRecord.getDeviceCode());
                    initRecordMap.put(boltInitRecord.getChannelAddress(), boltInitRecord);
                }
            }
        } catch (Exception e) {
            log.error("error:",e);
            e.printStackTrace();
        }
    }

    private void startDbThread() {
       final   int threadNum = 5;
        for (int i = 0; i < threadNum; i++) {
            dbThreadPool.execute(new DbInsertThread());
        }
    }
    @PreDestroy
  public void preStop(){
        log.info("关闭入库线程");
        DataDbGlobal.runAbleFlag.set(false);
        //优雅的关闭线程池
        dbThreadPool.shutdown();

  }
}
