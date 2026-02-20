package com.atfangyi.smart.venue.cloud.hosp.listener;

import com.atfangyi.smart.venue.cloud.hosp.service.ScheduleService;
import com.atfangyi.smart.venue.cloud.mq.constant.RabbitMqConst;
import com.atfangyi.smart.venue.cloud.vo.order.OrderMqVo;
import com.rabbitmq.client.Channel;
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
 * @date:  2025/10/5 16:35
 */
@Component
public class OrderRabbitListener {
    private static final Logger log = LoggerFactory.getLogger(OrderRabbitListener.class);

    @Autowired
    private ScheduleService scheduleService;


    @RabbitListener(
            bindings = {
                    @QueueBinding(
                            value = @Queue(value = RabbitMqConst.QUEUE_ORDER, durable = "true"),
                            exchange = @Exchange(value = RabbitMqConst.EXCHANGE_DIRECT_ORDER),
                            key = {
                                    RabbitMqConst.ROUTING_ORDER
                            }

                    )
            }
    )
    public void consumer(OrderMqVo orderMqVo, Channel channel, Message message) {
        if (orderMqVo == null) {
            log.error("order mq 接受消息失败");
        } else {
            scheduleService.updateSchedule(orderMqVo);
        }
    }

    @RabbitListener(
            bindings = {
                    @QueueBinding(
                            value = @Queue(value = "wx_pay_refund", durable = "true"),
                            exchange = @Exchange(value = "refund"),
                            key = {
                                    "wxRefund"
                            }
                    )
            }
    )
    public void RefundConsumer(OrderMqVo orderMqVo, Message message, Channel channel) {
        scheduleService.updateScheduleById(orderMqVo);
    }
}
