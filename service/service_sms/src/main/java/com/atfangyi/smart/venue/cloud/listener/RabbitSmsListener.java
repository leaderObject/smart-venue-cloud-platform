package com.atfangyi.smart.venue.cloud.listener;

import com.atfangyi.smart.venue.cloud.mq.constant.RabbitMqConst;
import com.atfangyi.smart.venue.cloud.service.SmsService;
import com.atfangyi.smart.venue.cloud.vo.msm.MsmVo;
import com.rabbitmq.client.Channel;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/*
 * @Author:  方毅
 * @date:  2025/10/5 17:38
 */
@Component
public class RabbitSmsListener {

    private static final Logger log = LoggerFactory.getLogger(RabbitSmsListener.class);


    @Autowired
    private SmsService smsService;

    @RabbitListener(
            bindings = {
                    @QueueBinding(
                            value = @Queue(value = RabbitMqConst.QUEUE_MSM_ITEM, durable = "true"),
                            exchange = @Exchange(value = RabbitMqConst.EXCHANGE_DIRECT_MSM),
                            key = {RabbitMqConst.ROUTING_MSM_ITEM}

                    )
            }
    )
    public void consumer(MsmVo msmVo, Channel channel, Message message) {
        System.out.println("sms rabbit 接收到消息");
        smsService.SendConsumer(msmVo);
    }


}
