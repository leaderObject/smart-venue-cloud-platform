package com.atfangyi.smart.venue.cloud.Impl;

/*
 * @Author:  方毅
 * @date:  2025/10/9 21:18
 */

import com.atfangyi.smart.venue.cloud.ServiceOrderFeign;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class ServiceOrderFeignImpl implements ServiceOrderFeign {
    @Override
    public Map<String, Object> dataModel(OrderCountQueryVo orderCountQueryVo) {
        log.error("远程调用order服务出现异常");
        return null;

    }
}
