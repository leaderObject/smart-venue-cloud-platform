package com.atfangyi.smart.venue.cloud.order.service;


import com.atfangyi.smart.venue.cloud.model.order.PaymentInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 支付信息表 服务类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-30 14:20:08
 */
public interface PaymentInfoService extends IService<PaymentInfo> {

    void updatePaymentStatus(Long orderId);

}
