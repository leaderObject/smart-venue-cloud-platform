package com.atfangyi.smart.venue.cloud;

/*
 * @Author:  方毅
 * @date:  2025/10/1 21:49
 */

import com.atfangyi.smart.venue.cloud.Impl.ServiceHospFeignImpl;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleOrderVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "service-hosp", url = "127.0.0.1:8201", fallback = ServiceHospFeignImpl.class)
public interface ServiceHospFeign {


    String PATH = "/user/hosp/schedule";


    @GetMapping(PATH + "/queryScheduleByScheduleId/{ScheduleId}")
    ScheduleOrderVo queryScheduleByScheduleId(@PathVariable String ScheduleId);

}