package com.data.activemq.impl;

import com.data.activemq.MqSenderService;
import com.data.common.bean.device.DeviceDataBean;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;



import org.springframework.stereotype.Service;

import javax.jms.*;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;

/**
 * @author liyudong
 * @version 1.0
 * @description activemq发送实现
 * @date 2023/10/13 11:08:22
 */
@Service("activemq-service")
@Slf4j
public class ActiveMqSenderServiceImpl implements MqSenderService {

    @Value("${data.device_data_queue}")
    private String queue;
    @Override
    public boolean send(DeviceDataBean msg) {
        jmsTemplate.send(queue, new MessageCreator() {
            @Override
            public Message createMessage(Session session) throws JMSException {
                ObjectMessage message = session.createObjectMessage(msg);
                message.setJMSDeliveryMode(DeliveryMode.PERSISTENT);
                return message;
            }
        });

      log.info("Message sent: " + msg);
        return true;
    }
    private final JmsTemplate jmsTemplate;

    @Autowired
    public ActiveMqSenderServiceImpl(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }


}
