package com.atfangyi.smart.venue.cloud.order.service;

import com.atfangyi.smart.venue.cloud.result.R;

import java.util.HashMap;
import java.util.Map;

/*
 * @Author:  方毅
 * @date:  2025/10/7 10:17
 */public interface WxPayService {
    String wxPay(Long orderId);

    Map<String, String> queryPayStatus(Long orderId);



}
