package com.data.thread;

import com.data.DataDbGlobal;
import com.data.bolt.master.domain.BoltChanelInitRecord;
import com.data.bolt.master.service.impl.BoltInitRecordServiceImpl;
import com.data.common.bean.device.DeviceDataBean;
import com.data.common.bean.device.DeviceModel;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.utils.spring.SpringUtils;
import com.data.process.ProcessServiceInf;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liyudong
 * @version 1.0
 * @description 数据库插入线程
 * @date 2023/10/16 11:17:15
 */
@Slf4j
public class DbInsertThread implements java.lang.Runnable {


    @Override
    public void run() {
        {
            while (DataDbGlobal.runAbleFlag.get()) {
                try {
                    Object data = DataDbGlobal.dataQueue.take();
                    log.info("DataDbGlobal.dataQueue.size{}", DataDbGlobal.dataQueue.size());
                    // 采集仪信息入库；从螺栓实例对象传入
                    if (data instanceof DeviceDataBean) {

                        DeviceDataBean deviceData = (DeviceDataBean) data;
                        DeviceModel dm = deviceData.getTargetObj();
                        if (dm instanceof BoltDeviceInstance) {
                            BoltDeviceInstance bean = (BoltDeviceInstance) dm;
                            //通道编码锁
                            synchronized (bean.getDeviceCode().intern()) {
                                deviceData.setEnterDbBeforeTime(System.currentTimeMillis());
                                ((ProcessServiceInf) SpringUtils.getBean("BoltProcessDataService")).insertLogicData(bean);
                                deviceData.setDbFinishedTime(System.currentTimeMillis());
                                log.info("performance(db): deviceCode={},cost time={}",deviceData.getDeviceCode(),deviceData.getDbFinishedTime()-deviceData.getEnterDbBeforeTime());
                            }
                            continue;
                        }

                        //螺栓初始化数据，从螺栓实例对象传入
                        if (dm instanceof ChannelConfigBean) {
                            ChannelConfigBean bean = (ChannelConfigBean) dm;
                                //设置初始值
                            ((ProcessServiceInf) SpringUtils.getBean("BoltProcessDataService")).insertSingleChannelInitData(bean);

                            continue;
                        }

                    }

                    if (data instanceof BoltChanelInitRecord) {
                        BoltChanelInitRecord bean = (BoltChanelInitRecord) data;


                        SpringUtils.getBean(BoltInitRecordServiceImpl.class).insertOrUpdateRecord(bean);


                    }

                } catch (Exception e) {
                    log.error("发生异常:{}",e.toString());

                }
            }


        }
    }


}
