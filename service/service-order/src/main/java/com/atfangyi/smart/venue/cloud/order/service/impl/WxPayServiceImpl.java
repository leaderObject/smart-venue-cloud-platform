package com.atfangyi.smart.venue.cloud.order.service.impl;

/*
 * @Author:  方毅
 * @date:  2025/10/7 10:17
 */

import cn.hutool.core.date.DateTime;
import com.atfangyi.smart.venue.cloud.enums.PaymentStatusEnum;
import com.atfangyi.smart.venue.cloud.enums.PaymentTypeEnum;
import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.model.order.OrderInfo;
import com.atfangyi.smart.venue.cloud.model.order.PaymentInfo;
import com.atfangyi.smart.venue.cloud.order.prop.WxPayProperties;
import com.atfangyi.smart.venue.cloud.order.service.OrderInfoService;
import com.atfangyi.smart.venue.cloud.order.service.PaymentInfoService;
import com.atfangyi.smart.venue.cloud.order.service.WxPayService;
import com.atfangyi.smart.venue.cloud.order.utils.HttpClient;
import com.atfangyi.smart.venue.cloud.result.R;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.wxpay.sdk.WXPayUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class WxPayServiceImpl implements WxPayService {

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private PaymentInfoService paymentInfoService;

    @Autowired
    private WxPayProperties wxPayProperties;


    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public String wxPay(Long orderId) {
        LambdaQueryWrapper<PaymentInfo> paymentInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        paymentInfoLambdaQueryWrapper.eq(PaymentInfo::getOrderId, orderId);
        List<PaymentInfo> list = paymentInfoService.list(paymentInfoLambdaQueryWrapper);
        int size = list.size();
        if (size > 0) {
            log.error("请勿重复提交订单{}", size);
            throw new YyghlException(500, "请勿重复提交订单");
        }
        OrderInfo orderInfo = orderInfoService.getById(orderId);
        if (orderInfo == null) {
            log.error("订单不存在");
            throw new YyghlException(500, "订单不存在");
        }
        PaymentInfo paymentInfo = new PaymentInfo();
        paymentInfo.setOrderId(orderInfo.getId());
        paymentInfo.setOutTradeNo(orderInfo.getOutTradeNo());
        /**
         * 支付类型  0wx 1 zfb
         */
        paymentInfo.setPaymentType(PaymentTypeEnum.WEIXIN.getStatus());
        paymentInfo.setTotalAmount(orderInfo.getAmount());
        paymentInfo.setSubject(new DateTime(orderInfo.getReserveDate()).
                toString("yyyy-MM-dd") + "|" + orderInfo.getHosname() + "|" +
                orderInfo.getDepname() + "|" + orderInfo.getTitle());
        paymentInfo.setPaymentStatus(PaymentStatusEnum.UNPAID.getStatus());
        if (!paymentInfoService.save(paymentInfo)) {
            log.error("生成订单错误error");
        }
        /**
         * WXPayUtil.generateNonceStr() 获取随机字符串
         * WXPayUtil.generateSignedXml(param, partnerkey) MAP转换为XML字符串（自动添加签名
         * WXPayUtil.xmlToMap(result) XML字符串转换为MAP
         */
        HashMap<String, String> map = new HashMap<>();
        map.put("appid", wxPayProperties.getAppid());
        map.put("mch_id", wxPayProperties.getPartner());
        map.put("nonce_str", WXPayUtil.generateNonceStr());
        map.put("body", "向程序员方毅支付");
        map.put("out_trade_no", paymentInfo.getOutTradeNo());
        map.put("total_fee", String.valueOf(paymentInfo.getTotalAmount().subtract(new BigDecimal("99"))));
        map.put("spbill_create_ip", "127.0.0.1");
        map.put("notify_url", "http://guli.shop/api/order/wxPay/payAsync");
        map.put("trade_type", "NATIVE");
        try {
            HttpClient httpClient = new HttpClient("https://api.mch.weixin.qq.com/pay/unifiedorder");
            httpClient.setXmlParam(WXPayUtil.generateSignedXml(map, wxPayProperties.getPartnerkey()));
            httpClient.setHttps(true);
            httpClient.post();
            //获取第三方返回结果
            String content = httpClient.getContent();
            Map<String, String> stringStringMap = WXPayUtil.xmlToMap(content);
            String url = "";
            if ("SUCCESS".equals(stringStringMap.get("result_code")) && "SUCCESS".equals(stringStringMap.get("return_code"))) {
                log.info("微信支付生成二维码成功{}", stringStringMap);
                url = stringStringMap.get("code_url");
            }
            return url;
        } catch (Exception e) {
            throw new RuntimeException(e);

        }
    }

    @Override
    public Map<String, String> queryPayStatus(Long orderId) {
        OrderInfo orderInfo = orderInfoService.getById(orderId);
        if (orderInfo == null) {
            log.error("订单数据异常编号->{}", orderId);
            throw new YyghlException(500, "订单数据异常");
        }
        HashMap<String, String> map = new HashMap<>();
        map.put("appid", wxPayProperties.getAppid());
        map.put("mch_id", wxPayProperties.getPartner());
        map.put("out_trade_no", orderInfo.getOutTradeNo());
        map.put("nonce_str", WXPayUtil.generateNonceStr());
        //WXPayUtil.generateSignedXml  会携带签名
        HttpClient httpClient = new HttpClient("https://api.mch.weixin.qq.com/pay/orderquery");
        httpClient.setHttps(true);
        try {
            httpClient.setXmlParam(WXPayUtil.generateSignedXml(map, wxPayProperties.getPartnerkey()));
            httpClient.post();
            String content = httpClient.getContent();
            Map<String, String> toMap = WXPayUtil.xmlToMap(content);
            if ("SUCCESS".equals(toMap.get("trade_state"))) {
                log.info("支付成功{}", toMap);
                PaymentInfo paymentInfo = new PaymentInfo();
                paymentInfo.setTradeNo(toMap.get("transaction_id"));
                paymentInfo.setCallbackTime(new Date());
                paymentInfo.setCallbackContent(toMap.get("trade_state_desc"));
                paymentInfo.setPaymentStatus(PaymentStatusEnum.PAID.getStatus());
                paymentInfoService.update(paymentInfo,Wrappers.lambdaQuery(PaymentInfo.class).eq(PaymentInfo::getOrderId,orderId));
            }
            log.info("支付结果{}", toMap);
            return toMap;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}