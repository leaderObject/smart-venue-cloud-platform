package com.atfangyi.smart.venue.cloud.order.service;


import com.atfangyi.smart.venue.cloud.model.order.OrderInfo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderQueryVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.joda.time.DateTime;

import java.util.Map;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-30 14:20:08
 */
public interface OrderInfoService extends IService<OrderInfo> {

    Object submitOrder(Long patientId, String scheduleId, String token);

    Page<OrderInfo> queryAllOrdersDetail(Long page, Long limit, OrderQueryVo orderQueryVo, String token);

    void updateOrderStatus(Long orderId);


    void refund(Long orderId);

    void orderPatientTaskJob(String  dateTime);

    Map<String, Object> dataModel(OrderCountQueryVo  orderCountQueryVo);

}
