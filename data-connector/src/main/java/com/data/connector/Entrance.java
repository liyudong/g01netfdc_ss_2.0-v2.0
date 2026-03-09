package com.data.connector;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;

import com.data.activemq.MqSenderService;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.bean.device.bolt.ProductTypeBean;
import com.data.connector.communication.check.CheckClientConnectThread;
import com.data.connector.process.background.DeviceCommandSendProcess;
import com.data.connector.process.background.DeviceDataDistributeProcess;
import com.data.connector.process.background.DeviceUnionDataSendProcess;
import com.data.connector.process.business.service.DeviceProcessService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author liyudong
 * @version 1.0
 * @description 初始化类
 * @date 2023/10/13 16:23:44
 */
@Component("receive-entrance")
@Slf4j
public class Entrance {
    /**
     * 本地监听端口
     */
    @Value("${netty.server.port}")
    private int port;
    /**
     * mq发送服务类
     */
    @Resource(name = "activemq-service")
    private MqSenderService mqSender;
    /**
     * 处理原始数据分发的线程池
     */
    @Resource(name = "originDataThread")
    private ThreadPoolExecutor poolExecutor;
    /**
     * 分发服务
     */


    @Resource(name = "BOLT_HANDLE")
    private DeviceProcessService deviceProcessService;

    public void init(DataConfigBean dataConfigBean, List<ProductTypeBean> list) {

        try {

            //初始化产品MAP
            log.info("初始化产品信息");
            initProductTypeList(list);
            //初始化采集仪信息
            log.info("初始化采集仪信息");
            initDeviceMap(dataConfigBean);




            //增加设备
            new Thread(() -> {
                try {

                    List<BoltDeviceInstance> deviceList = dataConfigBean.getDeviceList();

                    deviceList.forEach(a->{
                        deviceProcessService.addDevice(a);
                    });


                } catch (Exception e) {

                    throw new RuntimeException(e);
                }

            }).start();




            //接收TCP数据处理线程
            new Thread(new DeviceDataDistributeProcess(poolExecutor, deviceProcessService)).start();

            //转发数据线程启动
            new Thread(new DeviceUnionDataSendProcess(mqSender)).start();

            //延迟命令发送线程
            new Thread(new DeviceCommandSendProcess()).start();

            //检查客户端连接任务
            ScheduledExecutorService clientExecutor = Executors.newScheduledThreadPool(1);
            clientExecutor.scheduleWithFixedDelay(new CheckClientConnectThread(), 60, 30, TimeUnit.SECONDS);





        } catch (Exception e) {
            log.error("发生异常：{}", e.getMessage());

        }

    }

    /**
     * 初始化产品列表
     *
     * @param list
     */
    public void initProductTypeList(List<ProductTypeBean> list) {
        log.info("初始化产品列表");
        ConnectorGlobal.productMap.clear();
        for (ProductTypeBean bean : list) {
            ConnectorGlobal.productMap.put(bean.getCode(), bean);

        }

    }

    /**
     * 初始化采集仪Map
     * @param dataConfigBean
     */
   public void initDeviceMap(DataConfigBean dataConfigBean){
       try{
           List<BoltDeviceInstance> deviceList = dataConfigBean.getDeviceList();
           deviceList.forEach(a->{
               ConnectorGlobal.deviceInstanceMap.put(a.getDeviceCode(),a);
           });
       }catch (Exception e){
           e.printStackTrace();
       }

   }
    @PreDestroy
    public void stop() {
        log.info("-------------------------stop thread-----------");
        //停止线程
        ConnectorGlobal.globalRunningFlag.set(false);
        //关闭device实例

        //关闭通道实例
        log.info("-------------------------stop client -----------");
        ConnectorGlobal.ClientInstanceMap.forEach((k, v) -> {
            v.close();
        });
        //关闭服务端实例
        log.info("-------------------------stop server -----------");
        ConnectorGlobal.deviceServer.close();

    }




}
