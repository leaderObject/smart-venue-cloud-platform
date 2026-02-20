package com.atfangyi.smart.venue.cloud.impl;


 import com.atfangyi.smart.venue.cloud.ServiceUserFeign;
 import com.atfangyi.smart.venue.cloud.model.user.Patient;
 import org.slf4j.Logger;
 import org.slf4j.LoggerFactory;
 import org.springframework.stereotype.Component;


/*
 * @Author:  方毅
 * @date:  2025/9/16 21:57
 */
@Component
public class ServiceUserFeignImpl implements ServiceUserFeign {

    private  static  final Logger   log = LoggerFactory.getLogger(ServiceUserFeignImpl.class);


    @Override
    public Patient patient(Long Id) {
        log.error("远程服务调用出现异常{}",Id);
        return null;
    }
}
