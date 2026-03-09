package com.data.mq;

import com.data.DataDbGlobal;
import com.data.common.bean.device.DeviceDataBean;
import com.data.thread.DbInsertThread;
import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.Message;
import org.apache.activemq.command.ActiveMQObjectMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author liyudong
 * @version 1.0
 * @description activemq接收
 * @date 2023/10/16 11:13:13
 */
@Component
@ConditionalOnProperty(name = "data.vertx_tcp_run", havingValue = "true")
@Slf4j
public class ActiveMqListen {


    /**
     * , containerFactory = "jmsListenerContainerFactory"
     * 需要手工确认模式
     * @param message
     */
    @JmsListener(destination = "${data.device_data_queue}")
    public void onMessage(Message message) {
        try{

            if(DataDbGlobal.runAbleFlag.get()){
                ActiveMQObjectMessage messageObj  = (ActiveMQObjectMessage) message;
                DeviceDataBean data = (DeviceDataBean) messageObj.getObject();
                //记录出库时间
                data.setOutMqQueTime(System.currentTimeMillis());
                log.info("performance(mq cost): deviceCode={},cost ms={}",data.getDeviceCode(),data.getOutMqQueTime()-data.getEnterMqQueTime());
                //手工确认
                message.acknowledge();
                DataDbGlobal.dataQueue.add(data);
            }else{
                throw new RuntimeException("关闭程序");
            }



        }catch (Exception e){
            e.printStackTrace();
        }

    }

}
