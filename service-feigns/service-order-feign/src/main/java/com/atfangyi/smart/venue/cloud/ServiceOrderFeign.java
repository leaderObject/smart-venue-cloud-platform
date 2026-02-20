package com.atfangyi.smart.venue.cloud;

/*
 * @Author:  方毅
 * @date:  2025/10/9 21:15
 */

import com.atfangyi.smart.venue.cloud.Impl.ServiceOrderFeignImpl;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(value = "service-order", url = "127.0.0.1:8207", fallback = ServiceOrderFeignImpl.class)
public interface ServiceOrderFeign {

    @PostMapping("/order/order-info/dataModel")
    public Map<String, Object> dataModel(@RequestBody OrderCountQueryVo orderCountQueryVo);
}
