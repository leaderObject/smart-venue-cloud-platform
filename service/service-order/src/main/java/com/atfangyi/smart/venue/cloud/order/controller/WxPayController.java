package com.atfangyi.smart.venue.cloud.order.controller;


import com.atfangyi.smart.venue.cloud.mq.RabbitService;
import com.atfangyi.smart.venue.cloud.order.service.OrderInfoService;
import com.atfangyi.smart.venue.cloud.order.service.WxPayService;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
 * @Author:  方毅
 * @date:  2025/10/7 10:07
 */
@RestController
@RequestMapping("/order/wxPay")
public class WxPayController {

    @Autowired
    private WxPayService wxPayService;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private OrderInfoService orderInfoService;


    @GetMapping("/{OrderId}")
    @ApiOperation("微信支付")
    public R WxPay(@PathVariable Long OrderId) {
        return R.ok("url", wxPayService.wxPay(OrderId));
    }

    @GetMapping("/queryPayStatus/{OrderId}")
    @ApiOperation("查询订单支付状态")
    public R queryPayStatus(@PathVariable Long OrderId) {
        Map<String, String> map = wxPayService.queryPayStatus(OrderId);
        if (map == null) {
            return R.fail().setMessageResponse("支付错误");
        } else {
            if ("SUCCESS".equals(map.get("trade_state"))) {
                //想rabbit mq中发送方消息
                rabbitService.sendMessage("Order", "wxPay", OrderId);
                return R.fail().setMessageResponse("支付成功");
            }
        }
        return R.fail().setMessageResponse("支付中");
    }
    @GetMapping("/cancelOrder/{OrderId}")
    @ApiOperation("取消预约")
    public Result refund(@PathVariable Long OrderId) {
        orderInfoService.refund(OrderId);
        return Result.ok();
    }

}
