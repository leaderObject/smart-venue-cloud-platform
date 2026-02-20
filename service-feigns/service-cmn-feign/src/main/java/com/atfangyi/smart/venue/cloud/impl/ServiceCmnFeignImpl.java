package com.atfangyi.smart.venue.cloud.impl;

import com.atfangyi.smart.venue.cloud.ServiceCmnFeign;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/*
 * @Author:  方毅
 * @date:  2025/9/16 21:57
 */
@Component
public class ServiceCmnFeignImpl implements ServiceCmnFeign {
    private static final Logger log = LoggerFactory.getLogger(ServiceCmnFeignImpl.class);


    @Override
    public String queryDictValue(String value) {
        log.error("feign 调用出现异常{}", value);
        return "";
    }
}
