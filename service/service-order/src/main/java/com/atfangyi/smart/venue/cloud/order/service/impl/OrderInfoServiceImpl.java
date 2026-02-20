package com.atfangyi.smart.venue.cloud.order.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.atfangyi.smart.venue.cloud.ServiceHospFeign;
import com.atfangyi.smart.venue.cloud.ServiceUserFeign;
import com.atfangyi.smart.venue.cloud.enums.OrderStatusEnum;
import com.atfangyi.smart.venue.cloud.enums.PaymentStatusEnum;
import com.atfangyi.smart.venue.cloud.enums.PaymentTypeEnum;
import com.atfangyi.smart.venue.cloud.enums.RefundStatusEnum;
import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.model.order.OrderInfo;
import com.atfangyi.smart.venue.cloud.model.order.PaymentInfo;
import com.atfangyi.smart.venue.cloud.model.order.RefundInfo;
import com.atfangyi.smart.venue.cloud.model.user.Patient;
import com.atfangyi.smart.venue.cloud.model.user.UserInfo;
import com.atfangyi.smart.venue.cloud.mq.RabbitService;
import com.atfangyi.smart.venue.cloud.mq.constant.RabbitMqConst;
import com.atfangyi.smart.venue.cloud.order.mapper.OrderInfoMapper;
import com.atfangyi.smart.venue.cloud.order.prop.WxPayProperties;
import com.atfangyi.smart.venue.cloud.order.service.OrderInfoService;
import com.atfangyi.smart.venue.cloud.order.service.PaymentInfoService;
import com.atfangyi.smart.venue.cloud.order.service.RefundInfoService;
import com.atfangyi.smart.venue.cloud.order.utils.HttpClient;
import com.atfangyi.smart.venue.cloud.order.utils.HttpRequestHelper;
import com.atfangyi.smart.venue.cloud.util.JwtHelper;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleOrderVo;
import com.atfangyi.smart.venue.cloud.vo.msm.MsmVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderMqVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.wxpay.sdk.WXPayUtil;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-30 14:20:08
 */
@Service
@Slf4j
public class OrderInfoServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements OrderInfoService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private ServiceHospFeign serviceHospFeign;

    @Autowired
    private ServiceUserFeign serviceUserFeign;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private PaymentInfoService paymentInfoService;

    @Autowired
    private WxPayProperties wxPayProperties;

    @Autowired
    private RefundInfoService refundInfoService;


    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public Object submitOrder(Long patientId, String scheduleId, String token) {
        //获取就诊人信息
        Patient patient = serviceUserFeign.patient(patientId);
        //获取排班信息
        ScheduleOrderVo scheduleOrderVo = serviceHospFeign.queryScheduleByScheduleId(scheduleId);
        if (new DateTime(scheduleOrderVo.getStopTime()).isBeforeNow())
            throw new YyghlException(502, "超过当天的预约时间");
        HashMap<String, Object> map = new HashMap<>();
        map.put("hoscode", scheduleOrderVo.getHoscode());
        map.put("depcode", scheduleOrderVo.getDepcode());
        map.put("hosScheduleId", scheduleOrderVo.getHosScheduleId());
        map.put("reserveDate", scheduleOrderVo.getReserveDate());
        map.put("reserveTime", scheduleOrderVo.getReserveTime());
        map.put("amount", scheduleOrderVo.getAmount());
        JSONObject jsonObject = HttpRequestHelper.sendRequest(map, "http://localhost:9998/order/submitOrder");
        log.info("优化前响应数据{}", jsonObject);
        if (jsonObject == null) throw new YyghlException(500, "数据异常");
        jsonObject = JSONObject.parseObject(jsonObject.get("data").toString());
        log.info("优化后响应数据{}", jsonObject);
        if (!("0000".equals(jsonObject.get("resultCode")))) throw new YyghlException(501, "预约失败");
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setUserId(JwtHelper.getUserId(token));
        orderInfo.setOutTradeNo(System.currentTimeMillis() + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8) + new Random().nextInt(100000));
        orderInfo.setHoscode(scheduleOrderVo.getHoscode());
        orderInfo.setHosname(scheduleOrderVo.getHosname());
        orderInfo.setDepcode(scheduleOrderVo.getDepcode());
        orderInfo.setDepname(scheduleOrderVo.getDepname());
        orderInfo.setTitle(scheduleOrderVo.getTitle());
        orderInfo.setScheduleId(scheduleId);
        orderInfo.setReserveDate(scheduleOrderVo.getReserveDate());
        orderInfo.setReserveTime(scheduleOrderVo.getReserveTime());
        orderInfo.setPatientId(patientId);
        orderInfo.setPatientName(patient.getName());
        orderInfo.setPatientPhone(patient.getPhone());
        orderInfo.setHosRecordId(jsonObject.get("hosRecordId").toString());
        orderInfo.setNumber(jsonObject.getIntValue("number"));
        orderInfo.setFetchTime(jsonObject.get("fetchTime").toString());
        orderInfo.setFetchAddress(jsonObject.get("fetchAddress").toString());
        orderInfo.setAmount(scheduleOrderVo.getAmount());
        orderInfo.setOrderStatus(0);
        orderInfo.setQuitTime(scheduleOrderVo.getQuitTime());
        OrderMqVo orderMqVo = new OrderMqVo();
        orderMqVo.setScheduleId(scheduleId);
        orderMqVo.setReservedNumber(jsonObject.getIntValue("reservedNumber"));
        orderMqVo.setAvailableNumber(jsonObject.getIntValue("availableNumber"));
        MsmVo msmVo = new MsmVo();
        msmVo.setTemplateCode("您已成功预约" + scheduleOrderVo.getHosname() + "->" + scheduleOrderVo.getDepname());
        msmVo.setPhone(patient.getPhone());
        orderMqVo.setMsmVo(msmVo);
        /**
         * 给mq 发送消息
         */
        rabbitService.sendMessage(RabbitMqConst.EXCHANGE_DIRECT_ORDER, RabbitMqConst.ROUTING_ORDER, orderMqVo);
        log.info("发送消息{}", orderMqVo);
        /**
         发送短信消息
         */
        rabbitService.sendMessage(RabbitMqConst.EXCHANGE_DIRECT_MSM, RabbitMqConst.ROUTING_MSM_ITEM, msmVo);
        log.info("发送消息{}", msmVo);
        orderInfoMapper.insert(orderInfo);
        return orderInfo.getId();
    }

    @Override
    public Page<OrderInfo> queryAllOrdersDetail(Long page, Long limit, OrderQueryVo orderQueryVo, String token) {
        Long userId = JwtHelper.getUserId(token);
        LambdaQueryWrapper<OrderInfo> userInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userInfoLambdaQueryWrapper.eq(OrderInfo::getUserId, userId);
        Page<OrderInfo> orderInfoPage = orderInfoMapper.selectPage(new Page<>(page, limit), userInfoLambdaQueryWrapper);
        orderInfoPage.setRecords(orderInfoPage
                .getRecords().stream().map(orderInfo -> {
                    orderInfo.getParam().put("orderStatusString", orderInfo.getOrderStatus() == 0 ? "待支付" : "已支付");
                    return orderInfo;
                }).collect(Collectors.toList()));
        return orderInfoPage;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void updateOrderStatus(Long orderId) {
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setId(orderId);
        orderInfo.setOrderStatus(OrderStatusEnum.PAID.getStatus());
        orderInfoMapper.updateById(orderInfo);
        paymentInfoService.updatePaymentStatus(orderId);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void refund(Long orderId) {
        //1.查看是否超出预约时间
        OrderInfo orderInfo = orderInfoMapper.selectById(orderId);
        if (orderInfo == null) {
            throw new YyghlException(502, "数据异常orderInfo");
        }
//        if (new DateTime(orderInfo.getQuitTime()).isBeforeNow()) {
//            throw new YyghlException(502, "超过退号时间");
//        }
        LambdaQueryWrapper<PaymentInfo> paymentInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        paymentInfoLambdaQueryWrapper.eq(PaymentInfo::getOrderId, orderId).and(
                paymentInfoLambdaQueryWrapper1 ->
                        paymentInfoLambdaQueryWrapper1.eq(PaymentInfo::getOutTradeNo, orderInfo.getOutTradeNo()));
        PaymentInfo paymentInfo = paymentInfoService.getOne(paymentInfoLambdaQueryWrapper);
        if (paymentInfo == null) {
            throw new YyghlException(502, "数据异常paymentInfo");
        }
        RefundInfo refundInfo = new RefundInfo();
        refundInfo.setOrderId(orderId);
        refundInfo.setOutTradeNo(orderInfo.getOutTradeNo());
        refundInfo.setPaymentType(PaymentTypeEnum.WEIXIN.getStatus());
        refundInfo.setTradeNo(paymentInfo.getTradeNo());
        refundInfo.setTotalAmount(paymentInfo.getTotalAmount());
        refundInfo.setSubject(paymentInfo.getSubject());
        refundInfo.setRefundStatus(RefundStatusEnum.UNREFUND.getStatus());
        refundInfoService.save(refundInfo);
        HashMap<String, Object> map = new HashMap<>();
        map.put("hoscode", orderInfo.getHoscode());
        map.put("hosRecordId", orderInfo.getHosRecordId());
        //2.像第三发接口发送退号申请
        JSONObject jsonObject = HttpRequestHelper.sendRequest(map, "http://localhost:9998/order/updatePayStatus");
        if (jsonObject == null) {
            log.error("{}", jsonObject);
            throw new YyghlException(500, "数据异常");
        }
        //3.查询订单状态(是否支付)
        if (paymentInfo.getPaymentStatus() == PaymentStatusEnum.PAID.getStatus()) {
            HashMap<String, String> hashMap = new HashMap<>();
            hashMap.put("appid", wxPayProperties.getAppid());
            hashMap.put("mch_id", wxPayProperties.getPartner());
            hashMap.put("nonce_str", WXPayUtil.generateNonceStr());
            hashMap.put("out_trade_no", orderInfo.getOutTradeNo());
            hashMap.put("out_refund_no", "tk" + orderInfo.getOutTradeNo());
            hashMap.put("total_fee", "1");
            hashMap.put("refund_fee", "1");
            //进行退款
            HttpClient httpClient = new HttpClient("https://api.mch.weixin.qq.com/secapi/pay/refund");
            try {
                String xml = WXPayUtil.generateSignedXml(hashMap, wxPayProperties.getPartnerkey());
                httpClient.setHttps(true);
                httpClient.setCert(true);
                httpClient.setXmlParam(xml);
                httpClient.setCertPassword(wxPayProperties.getPartner());
                httpClient.post();
                log.info("httpClient->{}", httpClient.getContent());
                log.error("httpClientJSONObject->{}", JSONObject.parse(httpClient.getContent()));
                Map<String, String> stringStringMap = WXPayUtil.xmlToMap(httpClient.getContent());
                if ("SUCCESS".equals(stringStringMap.get("result_code"))) {
                    refundInfo.setRefundStatus(RefundStatusEnum.REFUND.getStatus());
                    refundInfoService.updateById(refundInfo);
                    log.info("退款成功 金额{}", stringStringMap.get("refund_fee"));
                    paymentInfo.setPaymentStatus(PaymentStatusEnum.REFUND.getStatus());
                    paymentInfoService.updateById(paymentInfo);
                } else {
                    log.error("退款失败");
                    throw new YyghlException("退款失败");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
        //4.向mq中发送消息 通知业务处理
        OrderMqVo orderMqVo = new OrderMqVo();
        orderMqVo.setScheduleId(orderInfo.getScheduleId());
        rabbitService.sendMessage("refund", "wxRefund", orderMqVo);
    }

    @Override
    public void orderPatientTaskJob(String dateTime) {
        LambdaQueryWrapper<OrderInfo> orderInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        orderInfoLambdaQueryWrapper.eq(OrderInfo::getReserveDate, dateTime);
        List<OrderInfo> orderInfos = orderInfoMapper.selectList(orderInfoLambdaQueryWrapper);
        if (orderInfos != null) {
            orderInfos.forEach(orderInfo -> {
                log.info("提醒就诊人为{},联系方式为{}", orderInfo.getPatientName(), orderInfo.getPatientPhone());
            });
        }
    }

    @Override
    public Map<String, Object> dataModel(OrderCountQueryVo orderQueryVo) {
        HashMap<String, Object> map = new HashMap<>();
        List<OrderCountVo> orderCountVos = orderInfoMapper.dataModel(orderQueryVo);
        if (!CollectionUtils.isEmpty(orderCountVos)) {
            map.put("dateList", orderCountVos.stream().map(OrderCountVo::getReserveDate).collect(Collectors.toList()));
            map.put("countList", orderCountVos.stream().map(OrderCountVo::getCount).collect(Collectors.toList()));
        }
        return map;
    }
}
