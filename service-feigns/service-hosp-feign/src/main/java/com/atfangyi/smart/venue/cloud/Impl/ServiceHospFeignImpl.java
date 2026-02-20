package com.atfangyi.smart.venue.cloud.Impl;

/*
 * @Author:  方毅
 * @date:  2025/10/1 21:51
 */

import com.atfangyi.smart.venue.cloud.ServiceHospFeign;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleOrderVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ServiceHospFeignImpl implements ServiceHospFeign {



    private static final Logger log = LoggerFactory.getLogger(ServiceHospFeignImpl.class);

    @Override
    public ScheduleOrderVo queryScheduleByScheduleId(String ScheduleId) {
        log.error("远程服务调用出现异常{}",ScheduleId);
        return null;
    }
}
