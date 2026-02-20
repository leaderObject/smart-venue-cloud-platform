package com.atfangyi.smart.venue.cloud.mq;

/*
 * @Author:  方毅
 * @date:  2025/10/4 21:09
 */

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RabbitService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public boolean sendMessage(String exchange, String routeKey, Object message) {
        rabbitTemplate.convertAndSend(exchange, routeKey, message);
        return true;
    }

}
