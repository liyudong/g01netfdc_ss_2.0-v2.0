package com.data.mq;

import com.data.common.bean.device.DeviceDataBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;
import org.springframework.stereotype.Service;

import javax.jms.*;

/**
 * @author liyudong
 * @version 1.0
 * @description 消息发送类
 * @date 2023/10/27 10:00:55
 */
@Service("connector-activeMq-service")
@Slf4j
public class ActiveMqSender {
    @Value("${data.device_data_queue}")
    private String queue;

    public boolean send(DeviceDataBean msg) {
        jmsTemplate.send(queue, new MessageCreator() {
            @Override
            public Message createMessage(Session session) throws JMSException {
                ObjectMessage message = session.createObjectMessage(msg);
                //设置持久化
                message.setJMSDeliveryMode(DeliveryMode.PERSISTENT);

                return message;
            }
        });
        log.info("Message sent: " + msg);
        return true;
    }
    private final JmsTemplate jmsTemplate;

    @Autowired
    public ActiveMqSender(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }
}
