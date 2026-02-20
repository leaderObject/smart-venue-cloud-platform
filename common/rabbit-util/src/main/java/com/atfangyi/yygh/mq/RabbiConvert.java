package com.atfangyi.smart.venue.cloud.mq;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;

/*
 * @Author:  方毅
 * @date:  2025/10/4 21:12
 */
@SpringBootConfiguration
public class RabbiConvert {

    /**
     * 可以将发送的pojo类型对象转那位json
     * 消费时  可以将发送的消息json格式转为pojo类型
     *
     * @return
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
