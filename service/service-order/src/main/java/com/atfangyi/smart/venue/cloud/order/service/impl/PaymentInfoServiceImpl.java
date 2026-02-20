package com.atfangyi.smart.venue.cloud.order.service.impl;


import com.atfangyi.smart.venue.cloud.enums.PaymentStatusEnum;
import com.atfangyi.smart.venue.cloud.model.order.PaymentInfo;
import com.atfangyi.smart.venue.cloud.order.mapper.PaymentInfoMapper;
import com.atfangyi.smart.venue.cloud.order.service.PaymentInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 支付信息表 服务实现类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-30 14:20:08
 */
@Service
public class PaymentInfoServiceImpl extends ServiceImpl<PaymentInfoMapper, PaymentInfo> implements PaymentInfoService {

    @Autowired
    private PaymentInfoMapper paymentInfoMapper;

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void updatePaymentStatus(Long orderId) {
        PaymentInfo paymentInfo = new PaymentInfo();
        paymentInfo.setOrderId(orderId);
        paymentInfo.setPaymentStatus(PaymentStatusEnum.PAID.getStatus());
        paymentInfoMapper.updateById(paymentInfo);
    }
}
