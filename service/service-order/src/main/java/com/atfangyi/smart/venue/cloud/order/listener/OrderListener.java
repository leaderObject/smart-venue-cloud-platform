package com.atfangyi.smart.venue.cloud.order.listener;

import com.atfangyi.smart.venue.cloud.model.order.PaymentInfo;
import com.atfangyi.smart.venue.cloud.order.service.OrderInfoService;
import com.atfangyi.smart.venue.cloud.order.service.PaymentInfoService;
import com.rabbitmq.client.Channel;
import org.joda.time.DateTime;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/*
 * @Author:  方毅
 * @date:  2025/10/7 17:24
 */
@Component
public class OrderListener {
    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private PaymentInfoService paymentInfoService;


    @RabbitListener(bindings =
            {
                  @QueueBinding(
                         value = @Queue(value = "OrderWxPay", durable = "true"),
                         exchange = @Exchange(value = "Order"),
                          key = {
                                 "wxPay"
                          }

                  )
            })
    public  void  consumer(Long OrderId, Message message , Channel channel){
        orderInfoService.updateOrderStatus(OrderId);
    }


    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(value = "orderPatientTaskJob"),
                    exchange = @Exchange(value = "order"),
                    key = {"PatientTaskJob"}
            )
    )
    public void orderPatientTaskJob(String  dateTime , Message message, Channel channel) {
        orderInfoService.orderPatientTaskJob(dateTime);
    }
}
